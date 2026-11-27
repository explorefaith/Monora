import json
import os
import sys
import urllib.request
from concurrent.futures import ThreadPoolExecutor, as_completed

OUT_DIR = "/home/explorearafat/Desktop/Monora/app/src/main/assets/covers"
TARGET = 170
SIZE = 512

PREFERRED_NATURE_IDS = [
    10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 28, 29, 37, 43, 46, 49, 52, 54,
    57, 60, 61, 66, 67, 68, 71, 76, 81, 82, 85, 89, 91, 94, 103, 104, 106,
    107, 108, 110, 111, 112, 113, 114, 115, 116, 117, 118, 119, 121, 122,
    125, 128, 132, 133, 136, 137, 140, 141, 142, 143, 144, 145, 146, 147,
    148, 149, 150, 151, 152, 153, 154, 155, 156, 158, 160, 161, 162, 163,
    164, 165, 166, 167, 168, 169, 170, 171, 172, 173, 174, 175, 176, 177,
    178, 179, 180, 181, 182, 183, 184, 185, 186, 187, 188, 189, 190, 191,
    192, 193, 194, 195, 196, 197, 198, 199, 200, 201, 202, 203, 204, 205,
    206, 207, 208, 209, 210, 211, 212, 213, 214, 215, 216, 217, 218, 219,
    1015, 1016, 1018, 1019, 1020, 1021, 1022, 1024, 1029, 1031, 1033, 1035,
    1036, 1037, 1038, 1039, 1041, 1042, 1043, 1044, 1045, 1047, 1048, 1049,
    1050, 1051, 1053, 1054, 1055, 1057, 1059, 1060, 1061, 1062, 1063, 1064,
    1065, 1066, 1067, 1068, 1069, 1070, 1071, 1072, 1073, 1074, 1075, 1076,
    1077, 1078, 1079, 1080, 1081, 1082, 1083, 1084
]

seen_ids = set(PREFERRED_NATURE_IDS)


def fetch_list_pages():
    entries = []
    for page in range(1, 11):
        try:
            with urllib.request.urlopen(
                f"https://picsum.photos/v2/list?page={page}&limit=100", timeout=20
            ) as response:
                entries.extend(json.load(response))
        except Exception as error:
            print(f"list page {page} failed: {error}", file=sys.stderr)
    return entries


def download_one(args):
    pic_id, out_path = args
    url = f"https://picsum.photos/id/{pic_id}/{SIZE}/{SIZE}?quality=74"
    try:
        with urllib.request.urlopen(url, timeout=25) as response:
            data = response.read()
        if len(data) < 4000:
            return None
        with open(out_path, "wb") as handle:
            handle.write(data)
        return out_path
    except Exception:
        return None


def main():
    os.makedirs(OUT_DIR, exist_ok=True)
    for stale in os.listdir(OUT_DIR):
        os.remove(os.path.join(OUT_DIR, stale))

    entries = fetch_list_pages()
    listed_ids = []
    for entry in entries:
        pic_id = int(entry["id"])
        if pic_id not in seen_ids:
            seen_ids.add(pic_id)
            listed_ids.append(pic_id)

    queue = [pid for pid in PREFERRED_NATURE_IDS] + listed_ids
    jobs = []
    counter = 1
    for pic_id in queue:
        if len(jobs) >= TARGET:
            break
        out_name = f"cover_{counter:03d}.jpg"
        jobs.append((pic_id, os.path.join(OUT_DIR, out_name)))
        counter += 1

    saved = []
    with ThreadPoolExecutor(max_workers=10) as pool:
        futures = {pool.submit(download_one, job): job for job in jobs}
        for future in as_completed(futures):
            result = future.result()
            if result is not None:
                saved.append(result)

    expected = {path for _, path in jobs}
    missing = expected - set(saved)
    if missing:
        print(f"{len(missing)} downloads failed, retrying with spare ids...")
        retry_jobs = []
        used_ids = {job[0] for job in jobs}
        for pic_id in listed_ids:
            if pic_id in used_ids:
                continue
            if len(retry_jobs) >= len(missing):
                break
            retry_jobs.append((pic_id, missing[len(retry_jobs)]))
        with ThreadPoolExecutor(max_workers=10) as pool:
            futures = {pool.submit(download_one, job): job for job in retry_jobs}
            for future in as_completed(futures):
                result = future.result()
                if result is not None:
                    saved.append(result)

    final = sorted(f for f in os.listdir(OUT_DIR) if f.endswith(".jpg"))
    total_bytes = sum(os.path.getsize(os.path.join(OUT_DIR, f)) for f in final)
    print(f"saved {len(final)} covers, {total_bytes / 1024 / 1024:.1f} MB total")
    if len(final) < TARGET:
        print("WARNING: fewer than target", file=sys.stderr)
        sys.exit(1)


if __name__ == "__main__":
    main()

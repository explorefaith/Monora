import { useEffect, useRef } from "react";

const libraryTracks = [
  { number: "01", title: "Paper Weather", artist: "Vera Lune", art: "art-a" },
  { number: "02", title: "Harbor Lights", artist: "Oskar Marten", art: "art-b" },
  { number: "03", title: "Glass Hours", artist: "Slow Static", art: "art-c", current: true },
  { number: "04", title: "Tin Roof", artist: "June Farrow", art: "art-d" },
  { number: "05", title: "Postcard Radio", artist: "Mireille", art: "art-e" },
  { number: "06", title: "Low Tide", artist: "Camellia Groove", art: "art-f" },
  { number: "07", title: "Night Bus North", artist: "Ada Quintet", art: "art-g" },
  { number: "08", title: "Winter Kitchen", artist: "Selim Duarte", art: "art-h" }
];

const equalizerBands = [
  { label: "60", db: "+6", fill: 72 },
  { label: "230", db: "+4", fill: 62 },
  { label: "910", db: "0", fill: 50 },
  { label: "3.6K", db: "+3", fill: 58 },
  { label: "14K", db: "+5", fill: 66 }
];

export default function Previews() {
  const previewsRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    const root = previewsRef.current;
    if (root === null) return;
    if (window.matchMedia("(prefers-reduced-motion: reduce)").matches) return;

    const phones = Array.from(root.querySelectorAll<HTMLElement>(".phone"));

    const onMove = (event: PointerEvent) => {
      for (const phone of phones) {
        const box = phone.getBoundingClientRect();
        const centerX = box.left + box.width / 2;
        const centerY = box.top + box.height / 2;
        const offsetX = (event.clientX - centerX) / (box.width / 2);
        const offsetY = (event.clientY - centerY) / (box.height / 2);
        const rotateY = Math.max(-1.2, Math.min(1.2, offsetX)) * 5;
        const rotateX = Math.max(-1.2, Math.min(1.2, -offsetY)) * 4;
        phone.style.transform = `perspective(1100px) rotateX(${rotateX}deg) rotateY(${rotateY}deg)`;
      }
    };

    const onLeave = () => {
      for (const phone of phones) {
        phone.style.transform = "perspective(1100px) rotateX(0deg) rotateY(0deg)";
      }
    };

    root.addEventListener("pointermove", onMove);
    root.addEventListener("pointerleave", onLeave);
    return () => {
      root.removeEventListener("pointermove", onMove);
      root.removeEventListener("pointerleave", onLeave);
    };
  }, []);

  return (
    <section className="section section-tint" id="previews">
      <div className="container">
        <div className="section-head">
          <h2>In the app</h2>
          <p className="lede">
            Three screens and the home screen widget, drawn exactly the way
            Monora draws them. Move the pointer over a phone — they tilt.
          </p>
        </div>
        <div className="previews" ref={previewsRef}>
          <figure className="phone">
            <div className="screen">
              <p className="scr-title">Library</p>
              <p className="scr-subtitle">8 tracks · 1 in queue</p>
              <div className="scr-search">Search title, artist, album</div>
              {libraryTracks.map((track) => (
                <div
                  key={track.number}
                  className={track.current ? "scr-track is-current" : "scr-track"}
                >
                  <span className="scr-num">{track.number}</span>
                  <span className={`thumb ${track.art}`} />
                  <span className="scr-track-text">
                    <b>{track.title}</b>
                    <i>{track.artist}</i>
                  </span>
                  {track.current && <span className="scr-live" />}
                </div>
              ))}
              <div className="mini">
                <div className="mini-row">
                  <span className="thumb thumb-sm art-c" />
                  <span className="mini-text">
                    <b>Glass Hours</b>
                    <i>Slow Static</i>
                  </span>
                  <span className="mini-btns">
                    <svg viewBox="0 0 24 24" aria-hidden="true">
                      <path d="M6 6h2v12H6zM18 6h2v12h-2zM8 12l8-6v12z" />
                    </svg>
                    <svg viewBox="0 0 24 24" aria-hidden="true">
                      <path d="M8 5h3v14H8zM13 5h3v14h-3z" />
                    </svg>
                    <svg viewBox="0 0 24 24" aria-hidden="true">
                      <path d="M16 6h2v12h-2zM4 6h2v12H4zM16 12L8 6v12z" />
                    </svg>
                  </span>
                </div>
              </div>
            </div>
            <figcaption>Library</figcaption>
          </figure>

          <figure className="phone">
            <div className="screen">
              <div className="scr-toprow">
                <span className="scr-chevron">&#9662;</span>
                <span className="scr-label">NOW PLAYING</span>
                <span className="scr-queue">&#8942;</span>
              </div>
              <div className="cover art-c">
                <span />
              </div>
              <p className="np-title">Paper Weather</p>
              <p className="np-artist">Vera Lune</p>
              <div className="np-seek">
                <span />
              </div>
              <div className="np-times">
                <span>2:41</span>
                <span>3:52</span>
              </div>
              <div className="np-controls">
                <svg viewBox="0 0 24 24" aria-hidden="true">
                  <path d="M4 7h3l3 3 4-4h5v2h-4.2l-3.4 3.4L8 8H4zm0 9h4l3.4-3.4 3.4 3.4H20v2h-6l-4-4-3 3H4z" />
                </svg>
                <svg viewBox="0 0 24 24" aria-hidden="true">
                  <path d="M6 6h2v12H6zM18 6h2v12h-2zM8 12l8-6v12z" />
                </svg>
                <span className="np-play">
                  <svg viewBox="0 0 24 24" aria-hidden="true">
                    <path d="M9 5h3v14H9zM14 5h3v14h-3z" />
                  </svg>
                </span>
                <svg viewBox="0 0 24 24" aria-hidden="true">
                  <path d="M16 6h2v12h-2zM4 6h2v12H4zM16 12L8 6v12z" />
                </svg>
                <svg viewBox="0 0 24 24" aria-hidden="true">
                  <path d="M4 7h3l3 3 4-4h5v2h-4.2l-3.4 3.4L8 8H4zm0 9h4l3.4-3.4 3.4 3.4H20v2h-6l-4-4-3 3H4z" />
                </svg>
              </div>
              <p className="np-lyrics">LYRICS</p>
            </div>
            <figcaption>Now playing</figcaption>
          </figure>

          <figure className="phone">
            <div className="screen">
              <p className="scr-title">Equalizer</p>
              <p className="scr-subtitle">Five bands, native DSP</p>
              <div className="scr-toggle">
                <span>Active</span>
                <span className="switch on" />
              </div>
              <div className="eq-sliders">
                {equalizerBands.map((band) => (
                  <div className="eq-band" key={band.label}>
                    <span className="eq-db">{band.db}</span>
                    <div className="eq-track">
                      <span
                        className="eq-fill"
                        style={{ height: `${band.fill}%` }}
                      />
                      <span
                        className="eq-knob"
                        style={{ bottom: `${band.fill}%` }}
                      />
                    </div>
                    <span className="eq-label">{band.label}</span>
                  </div>
                ))}
              </div>
              <div className="eq-presets">
                {["Flat", "Bass", "Vocal", "Treble", "Rock"].map((preset) => (
                  <span
                    key={preset}
                    className={preset === "Rock" ? "preset is-active" : "preset"}
                  >
                    {preset}
                  </span>
                ))}
              </div>
            </div>
            <figcaption>Equalizer</figcaption>
          </figure>
        </div>

        <div className="widget-wrap">
          <div className="widget">
            <div className="widget-text">
              <b>Paper Weather</b>
              <i>Vera Lune</i>
            </div>
            <div className="widget-btns">
              <span className="widget-dot" />
              <span className="widget-dot is-accent" />
              <span className="widget-dot" />
            </div>
          </div>
          <p className="widget-caption">Home screen widget</p>
        </div>
      </div>
    </section>
  );
}

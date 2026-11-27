const specs = [
  { value: "24/192", label: "Bit depth and sample rate the decode path accepts" },
  { value: "5", label: "Equalizer bands running inside the audio callback" },
  { value: "0", label: "Network calls for your library — music never leaves the device" },
  { value: "19 MB", label: "Installed size, with 199 built-in fallback covers" }
];

const formats = ["FLAC", "WAV", "MP3", "AAC", "M4A", "OGG", "OPUS"];

export default function Specs() {
  return (
    <section className="section" id="specs">
      <div className="container">
        <div className="section-head">
          <h2>By the numbers</h2>
        </div>
        <div className="specs">
          {specs.map((spec) => (
            <div className="spec" key={spec.value}>
              <p className="spec-value">{spec.value}</p>
              <p className="spec-label">{spec.label}</p>
            </div>
          ))}
        </div>
        <div className="formats">
          <p className="formats-label">Decodes to float PCM</p>
          <div className="format-chips">
            {formats.map((format) => (
              <span className="format-chip" key={format}>
                {format}
              </span>
            ))}
          </div>
        </div>
      </div>
    </section>
  );
}

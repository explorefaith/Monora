const stages = [
  { name: "On-device files", detail: "read straight from storage, no import step" },
  { name: "MediaCodec", detail: "hardware-accelerated decode to raw samples" },
  { name: "Lock-free queue", detail: "single producer, single consumer ring buffer" },
  { name: "Biquad equalizer", detail: "five bands applied inside the audio callback" },
  { name: "AAudio output", detail: "low-latency float stream to your headphones" }
];

export default function SignalPath() {
  return (
    <section className="band">
      <h2>The signal path</h2>
      <p className="band-note">
        Every sample travels this line. The red dot is yours.
      </p>
      <div className="pipeline" role="list">
        {stages.map((stage, index) => (
          <div className="stage-wrap" key={stage.name} role="listitem">
            <div className="stage">
              <p className="stage-name">{stage.name}</p>
              <p className="stage-detail">{stage.detail}</p>
            </div>
            {index < stages.length - 1 && (
              <div className="connector" aria-hidden="true">
                <span className="traveller" />
              </div>
            )}
          </div>
        ))}
      </div>
    </section>
  );
}

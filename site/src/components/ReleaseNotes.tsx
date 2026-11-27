const notes = [
  "The first build of the native engine — MediaCodec decode into a float AAudio pipeline",
  "Library, folders and a queue with instant track changes",
  "Synced lyrics from LRCLIB on the now playing screen",
  "Five-band equalizer with six presets and a custom vertical slider",
  "Home screen widget with play, pause and skip",
  "Signed release APK; the only network call is the lyrics lookup"
];

export default function ReleaseNotes() {
  return (
    <section className="section section-tint">
      <div className="container">
        <div className="section-head">
          <p className="section-eyebrow">Version 1.0.0</p>
          <h2>Inside the first release</h2>
          <p className="lede">
            Everything the first public build ships, nothing held back.
          </p>
        </div>
        <ul className="notes-list">
          {notes.map((note) => (
            <li key={note}>{note}</li>
          ))}
        </ul>
      </div>
    </section>
  );
}

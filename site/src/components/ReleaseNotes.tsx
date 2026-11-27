const notes = [
  "New home screen with featured music, listening stats and play counts",
  "Favorites — tap the heart on any song to keep it here",
  "Library tabs for songs, albums and artists with A-Z index and sorting",
  "Vinyl-disc mini player and a floating liquid-glass navigation bar",
  "199 built-in nature covers for songs without embedded artwork",
  "Synced lyrics, five-band equalizer, home screen widget",
  "Light, dark and system themes; signed release APK"
];

export default function ReleaseNotes() {
  return (
    <section className="section section-tint">
      <div className="container">
        <div className="section-head">
          <p className="section-eyebrow">Version 1.1.0</p>
          <h2>Inside version 1.1.0</h2>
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

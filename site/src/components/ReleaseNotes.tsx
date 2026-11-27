const notes = [
  "Online search and streaming — the Explore tab is powered by YouTube",
  "Quick Picks and mood chips: Energy, Relax, Workout and Focus",
  "Home screen with featured music, listening stats and play counts",
  "Favorites, library tabs for albums and artists, A-Z index",
  "Vinyl-disc mini player and floating liquid-glass navigation",
  "199 built-in nature covers for songs without embedded artwork",
  "Synced lyrics, five-band equalizer, light and dark themes"
];

export default function ReleaseNotes() {
  return (
    <section className="section section-tint">
      <div className="container">
        <div className="section-head">
          <p className="section-eyebrow">Version 1.2.0</p>
          <h2>Inside version 1.2.0</h2>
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

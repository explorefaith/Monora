export default function TopBar() {
  return (
    <header className="nav">
      <div className="nav-inner">
        <a className="brand" href="#top" aria-label="Monora home">
          <img src="/monora-mark.svg" alt="" width={20} height={20} />
          <span className="brand-name">Monora</span>
        </a>
        <nav className="nav-links" aria-label="Site">
          <a href="#previews">In the app</a>
          <a href="#features">Features</a>
          <a href="#specs">Details</a>
          <a href="#install">Install</a>
        </nav>
        <a className="nav-download" href="/Monora-v1.0.0.apk" download>
          Download
        </a>
      </div>
    </header>
  );
}

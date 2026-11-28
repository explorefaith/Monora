export default function Hero() {
  return (
    <section className="hero" id="top">
      <div className="hero-copy">
        <p className="hero-eyebrow">Offline music player for Android</p>
        <h1>
          All your music.
          <br />
          Nothing in the way.
        </h1>
        <p className="hero-sub">
          Monora plays the FLAC, WAV and MP3 files already on your phone — with
          synced lyrics, a five-band equalizer and a native audio engine built
          in C++. No account. No streaming. No noise.
        </p>
        <div className="hero-actions">
          <a className="btn-primary" href="/Monora-v1.3.1.apk" download>
            Download v1.3.1
          </a>
          <a className="btn-quiet" href="#previews">
            See what&rsquo;s inside
          </a>
        </div>
        <p className="meta-line">Free · 19 MB · Android 9 or newer</p>
      </div>
      <div className="hero-visual">
        <div className="hero-glow" aria-hidden="true" />
        <figure className="phone hero-phone">
          <div className="screen">
            <div className="scr-toprow">
              <span className="scr-chevron">&#9662;</span>
              <span className="scr-label">NOW PLAYING</span>
              <span className="scr-queue">&#8942;</span>
            </div>
            <div className="cover art-a">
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
        </figure>
      </div>
    </section>
  );
}

export default function Footer() {
  return (
    <footer className="foot">
      <div className="container">
        <div className="foot-columns">
          <div className="foot-brand">
            <div className="brand-row">
              <img src="/monora-mark.svg" alt="" width={22} height={22} />
              <span className="foot-brand-name">Monora</span>
            </div>
            <p>A local music player for Android, built on a native C++ engine.</p>
          </div>
          <div className="foot-col">
            <h4>Product</h4>
            <a href="/Monora-v1.2.3.apk" download>Download APK</a>
            <a href="#install">Install guide</a>
            <a href="#faq">Questions</a>
          </div>
          <div className="foot-col">
            <h4>Details</h4>
            <a href="#features">Features</a>
            <a href="#specs">Specifications</a>
            <a href="#previews">In the app</a>
          </div>
          <div className="foot-col">
            <h4>Credits</h4>
            <span>Source Serif 4 and Inter typefaces</span>
            <span>TagLib, LRCLIB, AAudio, MediaCodec</span>
            <span>Inspired by quiet software</span>
          </div>
        </div>
        <div className="foot-base">
          <span>© 2026 Monora</span>
          <span>Version 1.2.3 · Signed release</span>
        </div>
      </div>
    </footer>
  );
}

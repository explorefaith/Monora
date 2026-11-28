const features = [
  {
    icon: (
      <svg viewBox="0 0 24 24" aria-hidden="true">
        <ellipse cx="8" cy="17.5" rx="4.5" ry="3.5" />
        <path d="M12.5 17.5V5.5c2.6.6 5 2.6 5.4 5.5" />
      </svg>
    ),
    title: "Your files, your folders",
    body: "Browses the library straight from the device — full collection or folder by folder, with search across title, artist and album."
  },
  {
    icon: (
      <svg viewBox="0 0 24 24" aria-hidden="true">
        <path d="M3 12h2M7 8v8M11 5v14M15 9v6M19 11h2" />
      </svg>
    ),
    title: "Hi-resolution playback",
    body: "A MediaCodec-to-AAudio pipeline decodes FLAC, WAV and more into a float stream at up to 24-bit and 192 kHz."
  },
  {
    icon: (
      <svg viewBox="0 0 24 24" aria-hidden="true">
        <path d="M4 6h16M4 11h12M4 16h9" />
      </svg>
    ),
    title: "Synced lyrics",
    body: "Timed lyrics arrive from the LRCLIB open API and highlight line by line as the song plays."
  },
  {
    icon: (
      <svg viewBox="0 0 24 24" aria-hidden="true">
        <path d="M6 4v16M12 4v16M18 4v16" />
        <circle cx="6" cy="9" r="2" />
        <circle cx="12" cy="15" r="2" />
        <circle cx="18" cy="7" r="2" />
      </svg>
    ),
    title: "Five-band equalizer",
    body: "Biquad filters run inside the audio callback itself, with six presets and a custom vertical slider."
  },
  {
    icon: (
      <svg viewBox="0 0 24 24" aria-hidden="true">
        <rect x="3.5" y="3.5" width="17" height="17" rx="4" />
        <path d="M8 9h8M8 12.5h5" />
      </svg>
    ),
    title: "Home screen widget",
    body: "Play, pause and skip without opening the app — the widget tracks whatever is in the queue."
  },
  {
    icon: (
      <svg viewBox="0 0 24 24" aria-hidden="true">
        <path d="M12 3l7 3v5.5c0 4.4-3 8.2-7 9.5-4-1.3-7-5.1-7-9.5V6z" />
        <path d="M9.2 12.2l2 2 3.6-4" />
      </svg>
    ),
    title: "Nothing calls home",
    body: "No account, no telemetry, no ads. Your library never leaves the device."
  },
  {
    icon: (
      <svg viewBox="0 0 24 24" aria-hidden="true">
        <circle cx="12" cy="12" r="9" />
        <path d="M3 12h18M12 3c2.5 2.6 3.8 5.7 3.8 9S14.5 18.4 12 21M12 3c-2.5 2.6-3.8 5.7-3.8 9s1.3 6.4 3.8 9" />
      </svg>
    ),
    title: "Search and stream online",
    body: "The Explore tab searches YouTube for songs, then streams the audio straight into the same engine."
  }
];

export function Features() {
  return (
    <section className="section" id="features">
      <div className="container">
        <div className="section-head">
          <h2>Everything you need. Nothing you don&rsquo;t.</h2>
          <p className="lede">
            Monora is a player, not a platform. It does one job and stays out
            of the way while doing it.
          </p>
        </div>
        <div className="feature-grid">
          {features.map((feature) => (
            <div className="feature" key={feature.title}>
              <span className="feature-icon" aria-hidden="true">
                {feature.icon}
              </span>
              <h3>{feature.title}</h3>
              <p>{feature.body}</p>
            </div>
          ))}
        </div>
      </div>
    </section>
  );
}

export function UnderTheHood() {
  return (
    <section className="section section-dark">
      <div className="container">
        <div className="section-head">
          <h2>Under the hood</h2>
          <p className="lede">
            Most of Monora is a C++ library living inside the app. The Kotlin
            layer only draws the interface.
          </p>
        </div>
        <div className="hood-columns">
          <p>
            A MediaCodec stage decodes each file to raw samples, a lock-free
            queue hands them to an AAudio output stream, and the equalizer runs
            inside the audio callback itself. Track changes are prepared ahead
            of time so songs follow one another without a pause.
          </p>
          <p>
            Metadata and embedded cover art come from TagLib, synced lyrics
            from the LRCLIB open API, and the whole thing builds to a nineteen
            megabyte APK — smaller than a single streaming app update.
          </p>
        </div>
        <div className="pipeline">
          {[
            ["On-device files", "read straight from storage"],
            ["MediaCodec", "decode to raw samples"],
            ["Lock-free queue", "single producer, single consumer"],
            ["Biquad equalizer", "applied in the audio callback"],
            ["AAudio output", "low-latency float stream"]
          ].map(([name, detail], index, all) => (
            <div className="stage-wrap" key={name}>
              <div className="stage">
                <p className="stage-name">{name}</p>
                <p className="stage-detail">{detail}</p>
              </div>
              {index < all.length - 1 && (
                <div className="connector" aria-hidden="true">
                  <span className="traveller" />
                </div>
              )}
            </div>
          ))}
        </div>
      </div>
    </section>
  );
}

const installSteps = [
  "Download the APK below. Your browser may warn that the file type can harm your device; that is the standard notice for any app installed outside a store.",
  "Open the file from your notifications or downloads. When Android asks, allow installs from that source once.",
  "Tap install. The system shows what permissions the app requests; nothing here touches contacts, location or the network beyond lyrics.",
  "Open Monora and grant audio access. Your library appears within a second and playback starts from the first tap."
];

export function InstallGuide() {
  return (
    <section className="section" id="install">
      <div className="container">
        <div className="section-head">
          <h2>Installing</h2>
          <p className="lede">
            Four steps, about a minute. The APK is signed and verified the
            first time it runs.
          </p>
        </div>
        <ol className="steps">
          {installSteps.map((step, index) => (
            <li key={index}>
              <span className="step-num" aria-hidden="true">
                {index + 1}
              </span>
              {step}
            </li>
          ))}
        </ol>
        <div className="center-actions">
          <a className="btn-primary" href="/Monora-v1.2.3.apk" download>
            Download v1.2.3
          </a>
        </div>
      </div>
    </section>
  );
}

const questionCards = [
  {
    question: "Why install outside a store?",
    answer:
      "Monora is distributed directly, the way a small project ships. There is no store listing to review, no account to create, and the APK you download is the exact file built from source."
  },
  {
    question: "Does it stream music?",
    answer:
      "No. Monora is deliberately offline. The single network request it can make fetches timed lyrics for the song in play, and only while a song is playing."
  },
  {
    question: "What happens with large libraries?",
    answer:
      "The library view is backed by the system media index, so thousands of tracks list instantly. Folder browsing reads storage directly and tags each file on demand."
  }
];

export function Questions() {
  return (
    <section className="section section-tint" id="faq">
      <div className="container">
        <div className="section-head">
          <h2>Questions</h2>
        </div>
        <div className="qa">
          {questionCards.map((card) => (
            <div className="qa-item" key={card.question}>
              <h3>{card.question}</h3>
              <p>{card.answer}</p>
            </div>
          ))}
        </div>
      </div>
    </section>
  );
}

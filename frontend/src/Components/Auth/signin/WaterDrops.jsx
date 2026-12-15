export const WaterBubbleAvatar = () => (
  <div className="water-bubble-avatar" aria-hidden="true">
    <div className="bubble-sphere">
      {/* Specular curved reflection on glass bubble */}
      <span className="bubble-specular-top"></span>
      <span className="bubble-specular-bottom"></span>
      {/* User silhouette icon */}
      <svg className="bubble-user-icon" viewBox="0 0 24 24" fill="none" stroke="#ffffff" strokeWidth="2.2">
        <circle cx="12" cy="8" r="4.2" fill="#ffffff" />
        <path d="M4.5 19.5c0-4 3.5-6.5 7.5-6.5s7.5 2.5 7.5 6.5" fill="#ffffff" />
      </svg>
    </div>
  </div>
);

export const WaterSplashes = () => (
  <div className="water-splashes-bg" aria-hidden="true">
    {/* Left Splash SVG */}
    <svg className="water-splash splash-left" viewBox="0 0 220 340" fill="none" xmlns="http://www.w3.org/2000/svg">
      <defs>
        <linearGradient id="splashGradL" x1="0%" y1="0%" x2="100%" y2="100%">
          <stop offset="0%" stopColor="#38bdf8" stopOpacity="0.85" />
          <stop offset="60%" stopColor="#0284c7" stopOpacity="0.75" />
          <stop offset="100%" stopColor="#0369a1" stopOpacity="0.9" />
        </linearGradient>
      </defs>
      {/* Caustic fluid splash */}
      <path
        d="M 190 30 C 130 20, 40 70, 30 140 C 20 200, 70 240, 100 270 C 140 310, 190 330, 210 330 L 210 30 Z"
        fill="url(#splashGradL)"
      />
      {/* Specular highlight curve */}
      <path
        d="M 180 50 C 120 40, 60 90, 52 145 C 44 200, 85 235, 115 265"
        stroke="#ffffff"
        strokeWidth="6"
        strokeLinecap="round"
        opacity="0.6"
      />
      <path
        d="M 170 65 C 130 60, 85 100, 75 145"
        stroke="#ffffff"
        strokeWidth="2.5"
        strokeLinecap="round"
        opacity="0.8"
      />
    </svg>

    {/* Right Splash SVG */}
    <svg className="water-splash splash-right" viewBox="0 0 220 340" fill="none" xmlns="http://www.w3.org/2000/svg">
      <defs>
        <linearGradient id="splashGradR" x1="100%" y1="0%" x2="0%" y2="100%">
          <stop offset="0%" stopColor="#38bdf8" stopOpacity="0.85" />
          <stop offset="60%" stopColor="#0284c7" stopOpacity="0.75" />
          <stop offset="100%" stopColor="#0369a1" stopOpacity="0.9" />
        </linearGradient>
      </defs>
      {/* Caustic fluid splash */}
      <path
        d="M 10 60 C 70 50, 150 90, 175 150 C 195 200, 170 250, 140 280 C 100 320, 30 335, 10 335 L 10 60 Z"
        fill="url(#splashGradR)"
      />
      {/* Specular highlight curve */}
      <path
        d="M 25 80 C 80 70, 145 110, 160 160 C 175 205, 150 245, 120 275"
        stroke="#ffffff"
        strokeWidth="6"
        strokeLinecap="round"
        opacity="0.6"
      />
      <path
        d="M 40 95 C 85 90, 130 125, 140 160"
        stroke="#ffffff"
        strokeWidth="2.5"
        strokeLinecap="round"
        opacity="0.8"
      />
    </svg>
  </div>
);

export const ScatteredDroplets = () => (
  <div className="scattered-droplets" aria-hidden="true">
    {/* Left side droplets */}
    <div className="water-drop drop-1"></div>
    <div className="water-drop drop-2"></div>
    <div className="water-drop drop-3"></div>
    <div className="water-drop drop-4"></div>
    <div className="water-drop drop-5"></div>

    {/* Right side droplets */}
    <div className="water-drop drop-6"></div>
    <div className="water-drop drop-7"></div>
    <div className="water-drop drop-8"></div>
    <div className="water-drop drop-9"></div>
    <div className="water-drop drop-10"></div>
  </div>
);

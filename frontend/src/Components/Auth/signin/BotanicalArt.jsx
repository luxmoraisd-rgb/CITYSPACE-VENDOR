import cityspaceLogo from "../../../Assets/cityspace-logo.png";

export const BlossomBrand = () => (
  <div className="blossom-brand-container cityspace-auth-logo-badge">
    <img src={cityspaceLogo} alt="CitySpace" className="cityspace-auth-logo-img" />
  </div>
);

export const BotanicalArtwork = () => (
  <div className="botanical-art-layer" aria-hidden="true">
    <svg
      className="botanical-art-svg"
      viewBox="0 0 1440 900"
      preserveAspectRatio="xMidYMid slice"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
    >
      <defs>
        {/* Gradients */}
        <linearGradient id="bgForestGrad" x1="0%" y1="0%" x2="100%" y2="100%">
          <stop offset="0%" stopColor="#fde68a" />
          <stop offset="30%" stopColor="#d99b26" />
          <stop offset="65%" stopColor="#2c2419" />
          <stop offset="100%" stopColor="#14161d" />
        </linearGradient>

        <linearGradient id="leafGreenGrad1" x1="0%" y1="0%" x2="100%" y2="100%">
          <stop offset="0%" stopColor="#b4770b" />
          <stop offset="100%" stopColor="#2a2216" />
        </linearGradient>

        <linearGradient id="leafGreenGrad2" x1="0%" y1="0%" x2="0%" y2="100%">
          <stop offset="0%" stopColor="#ffc857" />
          <stop offset="100%" stopColor="#6b4a10" />
        </linearGradient>

        <linearGradient id="leafPeachTipGrad" x1="0%" y1="0%" x2="100%" y2="100%">
          <stop offset="0%" stopColor="#fcd34d" />
          <stop offset="45%" stopColor="#f59e0b" />
          <stop offset="100%" stopColor="#43724c" />
        </linearGradient>

        <linearGradient id="warmLeafGrad" x1="0%" y1="0%" x2="100%" y2="80%">
          <stop offset="0%" stopColor="#fde68a" />
          <stop offset="40%" stopColor="#f6ad55" />
          <stop offset="100%" stopColor="#486e4e" />
        </linearGradient>
      </defs>

      {/* 1. Base Forest Gradient */}
      <rect width="1440" height="900" fill="url(#bgForestGrad)" />

      {/* 2. The Organic Asymmetrical Curved White Island Shape (matches image) */}
      <path
        d="M 0 0
           L 960 0
           C 920 180, 880 320, 940 420
           C 1000 520, 880 680, 680 730
           C 500 780, 360 830, 240 760
           C 140 700, 100 560, 0 540
           Z"
        fill="#ffffff"
      />

      {/* ---------- Right Foliage & Tropical Leaves ---------- */}
      <g className="foliage-right">
        {/* Deep tall palm frond */}
        <path
          d="M 1240 900 C 1220 580, 1260 280, 1310 120 C 1315 110, 1335 150, 1345 280 C 1365 520, 1360 760, 1350 900 Z"
          fill="url(#leafGreenGrad1)"
        />
        {/* Palm frond leaf segments right */}
        <path
          d="M 1285 220 Q 1380 200, 1420 280 Q 1360 320, 1290 310 Z"
          fill="#3b6944"
        />
        <path
          d="M 1270 330 Q 1400 320, 1440 400 Q 1370 440, 1270 410 Z"
          fill="#315839"
        />

        {/* Large Banana / Monstera Leaf reaching into center with peach/golden tip */}
        <path
          d="M 1200 650
             C 1120 480, 980 360, 880 340
             C 940 310, 1060 300, 1160 380
             C 1240 440, 1270 540, 1290 680
             Z"
          fill="url(#warmLeafGrad)"
        />
        {/* Leaf center spine */}
        <path
          d="M 1240 660 C 1140 480, 1020 360, 880 340"
          stroke="#4b6b45"
          strokeWidth="3.5"
          strokeLinecap="round"
        />

        {/* Medium lower leaf with golden tip */}
        <path
          d="M 1150 780
             C 1060 640, 940 560, 840 560
             C 910 520, 1020 520, 1110 590
             C 1170 640, 1190 710, 1220 810
             Z"
          fill="url(#leafPeachTipGrad)"
        />

        {/* Upright dark tropical leaf behind */}
        <path
          d="M 1120 900
             C 1080 720, 1050 560, 1100 450
             C 1160 470, 1220 600, 1240 760
             C 1250 820, 1240 880, 1220 900
             Z"
          fill="#2b5235"
        />

        {/* Pale yellow/coral hanging leaf sprout */}
        <path
          d="M 940 800
             C 910 740, 870 660, 840 620
             C 860 640, 890 670, 920 720
             C 950 770, 960 830, 970 870
             Z"
          fill="#fcd34d"
          opacity="0.9"
        />

        {/* Delicate goldenrod / chamomile wildflower sprigs */}
        <g stroke="#9abf88" strokeWidth="2" strokeLinecap="round">
          <line x1="1080" y1="650" x2="1040" y2="520" />
          <line x1="1055" y1="560" x2="1030" y2="530" />
          <line x1="1062" y1="540" x2="1075" y2="505" />
          <line x1="1045" y1="530" x2="1055" y2="495" />
        </g>
        {/* Flower heads */}
        <circle cx="1040" cy="515" r="5" fill="#fef08a" />
        <circle cx="1025" cy="525" r="4.5" fill="#fde047" />
        <circle cx="1075" cy="500" r="5" fill="#fef08a" />
        <circle cx="1055" cy="490" r="4" fill="#fde047" />
        <circle cx="1065" cy="530" r="3.5" fill="#fde047" />

        {/* Fern / Eucalyptus sprig right */}
        <path
          d="M 1250 850 Q 1280 700 1340 600"
          stroke="#426d48"
          strokeWidth="3"
          strokeLinecap="round"
        />
        <circle cx="1295" cy="710" r="14" fill="#6ba071" opacity="0.85" />
        <circle cx="1320" cy="650" r="16" fill="#75aa7b" opacity="0.9" />
        <circle cx="1340" cy="595" r="13" fill="#88be8f" />
      </g>

      {/* ---------- Left Foliage & Tropical Leaves ---------- */}
      <g className="foliage-left">
        {/* Large sweeping dark forest leaf on bottom left */}
        <path
          d="M 0 900
             C 40 760, 90 620, 180 520
             C 210 560, 200 660, 160 760
             C 120 840, 80 880, 0 900
             Z"
          fill="url(#leafGreenGrad1)"
        />
        {/* Pale yellow/coral leaf tip */}
        <path
          d="M 50 860
             C 70 780, 100 710, 140 650
             C 150 670, 145 710, 130 760
             Z"
          fill="#fef08a"
          opacity="0.75"
        />

        {/* Layered sage fern branches rising from bottom-left */}
        <path
          d="M 40 900 Q 80 720 120 580 Q 90 640 40 750 Z"
          fill="#44754d"
        />
        <path
          d="M 0 740 Q 60 620 110 510 Q 50 560 0 650 Z"
          fill="#5a8e63"
          opacity="0.85"
        />

        {/* Delicate botanical branches and leaflets */}
        <path
          d="M 10 900 Q 120 850 200 810"
          stroke="#689a71"
          strokeWidth="2.5"
          strokeLinecap="round"
        />
        {Array.from({ length: 6 }).map((_, i) => (
          <ellipse
            key={i}
            cx={50 + i * 26}
            cy={880 - i * 14}
            rx={9}
            ry={4.5}
            transform={`rotate(${-35 + i * 5} ${50 + i * 26} ${880 - i * 14})`}
            fill="#a3cca6"
            opacity="0.9"
          />
        ))}
      </g>

      {/* ---------- Bottom Foliage Fringe ---------- */}
      <g className="foliage-bottom">
        {/* Delicate horizontal fern fringe */}
        <path
          d="M 280 900 Q 380 840 500 860 Q 640 820 780 860 Q 880 830 980 900 Z"
          fill="#1b3823"
        />
        {/* Leaflet sprigs along bottom */}
        {Array.from({ length: 14 }).map((_, i) => (
          <path
            key={i}
            d={`M ${300 + i * 48} 900 Q ${315 + i * 48} ${850 - (i % 3) * 12} ${330 + i * 48} 900 Z`}
            fill={i % 2 === 0 ? "#43704b" : "#63966c"}
            opacity="0.8"
          />
        ))}
      </g>
    </svg>
  </div>
);

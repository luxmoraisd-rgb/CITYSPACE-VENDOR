import { useMemo } from "react";

export default function AnimatedCat({
  isPasswordFocused = false,
  showPassword = false,
  isInputFocused = false,
  lookTarget = 0, // -1 (left), 0 (center), 1 (right)
}) {
  // If password field is active and hidden: cover eyes
  const isCoveringEyes = isPasswordFocused && !showPassword;
  // If password field is active and shown: peeking through paws!
  const isPeeking = isPasswordFocused && showPassword;

  const pupilShiftX = useMemo(() => {
    if (isCoveringEyes) return 0;
    return lookTarget * 4;
  }, [isCoveringEyes, lookTarget]);

  const pupilShiftY = useMemo(() => {
    if (isCoveringEyes) return 0;
    return isInputFocused ? 4 : 0;
  }, [isCoveringEyes, isInputFocused]);

  return (
    <div className={`animated-cat-wrap ${isCoveringEyes ? "is-covering" : ""} ${isPeeking ? "is-peeking" : ""}`}>
      <svg
        className="animated-cat-svg"
        viewBox="0 0 240 180"
        fill="none"
        xmlns="http://www.w3.org/2000/svg"
        aria-hidden="true"
      >
        <defs>
          {/* Fur Gradient */}
          <linearGradient id="catFurGrad" x1="0%" y1="0%" x2="0%" y2="100%">
            <stop offset="0%" stopColor="#ffb067" />
            <stop offset="50%" stopColor="#f9923b" />
            <stop offset="100%" stopColor="#e87922" />
          </linearGradient>

          {/* Inner Ear Gradient */}
          <linearGradient id="catEarGrad" x1="0%" y1="0%" x2="0%" y2="100%">
            <stop offset="0%" stopColor="#ffb8cc" />
            <stop offset="100%" stopColor="#f472b6" />
          </linearGradient>

          {/* Blush Gradient */}
          <radialGradient id="catBlushGrad" cx="50%" cy="50%" r="50%">
            <stop offset="0%" stopColor="#f43f5e" stopOpacity="0.45" />
            <stop offset="100%" stopColor="#f43f5e" stopOpacity="0" />
          </radialGradient>

          {/* Eye clip paths */}
          <clipPath id="leftEyeClip">
            <ellipse cx="92" cy="100" rx="14" ry="16" />
          </clipPath>
          <clipPath id="rightEyeClip">
            <ellipse cx="148" cy="100" rx="14" ry="16" />
          </clipPath>
        </defs>

        {/* ---------- Ears ---------- */}
        <g className="cat-ears">
          {/* Left Ear */}
          <g className="cat-ear-left">
            <path
              d="M 64 78 Q 42 22 45 18 Q 50 16 100 48 Z"
              fill="url(#catFurGrad)"
              stroke="#cc6410"
              strokeWidth="2.5"
              strokeLinejoin="round"
            />
            <path
              d="M 66 72 Q 52 30 55 26 Q 59 25 92 50 Z"
              fill="url(#catEarGrad)"
            />
            {/* Fluffy ear tuft */}
            <path
              d="M 58 50 Q 68 56 64 68 M 62 42 Q 74 50 70 64"
              stroke="#ffffff"
              strokeWidth="2.5"
              strokeLinecap="round"
            />
          </g>

          {/* Right Ear (curled cute flop or perky) */}
          <g className="cat-ear-right">
            <path
              d="M 176 78 Q 198 22 195 18 Q 190 16 140 48 Z"
              fill="url(#catFurGrad)"
              stroke="#cc6410"
              strokeWidth="2.5"
              strokeLinejoin="round"
            />
            <path
              d="M 174 72 Q 188 30 185 26 Q 181 25 148 50 Z"
              fill="url(#catEarGrad)"
            />
            {/* Fluffy ear tuft */}
            <path
              d="M 182 50 Q 172 56 176 68 M 178 42 Q 166 50 170 64"
              stroke="#ffffff"
              strokeWidth="2.5"
              strokeLinecap="round"
            />
          </g>
        </g>

        {/* ---------- Head Body ---------- */}
        <g className="cat-head">
          {/* Main Head Base */}
          <ellipse
            cx="120"
            cy="104"
            rx="66"
            ry="58"
            fill="url(#catFurGrad)"
            stroke="#cc6410"
            strokeWidth="2.5"
          />

          {/* White Chest & Muzzle Patch */}
          <path
            d="M 78 120 C 72 152 168 152 162 120 C 152 98 88 98 78 120 Z"
            fill="#ffffff"
          />

          {/* Cute White Forehead Blaze (like the puppy in the reference image) */}
          <path
            d="M 112 50 C 114 74 104 88 104 104 C 110 110 130 110 136 104 C 136 88 126 74 128 50 C 122 48 118 48 112 50 Z"
            fill="#ffffff"
          />

          {/* Forehead Stripes */}
          <path
            d="M 98 62 Q 106 68 102 76 M 142 62 Q 134 68 138 76"
            stroke="#d96b14"
            strokeWidth="3"
            strokeLinecap="round"
          />

          {/* Cheeks Blushing */}
          <ellipse cx="72" cy="118" rx="14" ry="9" fill="url(#catBlushGrad)" />
          <ellipse cx="168" cy="118" rx="14" ry="9" fill="url(#catBlushGrad)" />

          {/* Whiskers Left */}
          <g className="cat-whiskers-left">
            <path d="M 64 116 Q 42 112 24 116" stroke="#475569" strokeWidth="1.8" strokeLinecap="round" />
            <path d="M 62 123 Q 40 124 22 130" stroke="#475569" strokeWidth="1.8" strokeLinecap="round" />
            <path d="M 65 130 Q 44 135 26 144" stroke="#475569" strokeWidth="1.8" strokeLinecap="round" />
          </g>

          {/* Whiskers Right */}
          <g className="cat-whiskers-right">
            <path d="M 176 116 Q 198 112 216 116" stroke="#475569" strokeWidth="1.8" strokeLinecap="round" />
            <path d="M 178 123 Q 200 124 218 130" stroke="#475569" strokeWidth="1.8" strokeLinecap="round" />
            <path d="M 175 130 Q 196 135 214 144" stroke="#475569" strokeWidth="1.8" strokeLinecap="round" />
          </g>

          {/* ---------- Eyes ---------- */}
          {!isCoveringEyes ? (
            <g className="cat-eyes-open">
              {/* Left Eye White */}
              <ellipse cx="92" cy="100" rx="14" ry="16" fill="#ffffff" stroke="#261b14" strokeWidth="2" />
              {/* Left Pupil & Iris */}
              <g
                clipPath="url(#leftEyeClip)"
                style={{
                  transform: `translate(${pupilShiftX}px, ${pupilShiftY}px)`,
                  transition: "transform 0.15s ease-out",
                }}
              >
                <circle cx="92" cy="100" r="12" fill="#2d1d14" />
                <circle cx="92" cy="101" r="10.5" fill="#4a2e1d" />
                {/* Big shine */}
                <circle cx="88" cy="94" r="5" fill="#ffffff" />
                {/* Small shine */}
                <circle cx="97" cy="105" r="2.2" fill="#ffffff" />
              </g>

              {/* Right Eye White */}
              <ellipse cx="148" cy="100" rx="14" ry="16" fill="#ffffff" stroke="#261b14" strokeWidth="2" />
              {/* Right Pupil & Iris */}
              <g
                clipPath="url(#rightEyeClip)"
                style={{
                  transform: `translate(${pupilShiftX}px, ${pupilShiftY}px)`,
                  transition: "transform 0.15s ease-out",
                }}
              >
                <circle cx="148" cy="100" r="12" fill="#2d1d14" />
                <circle cx="148" cy="101" r="10.5" fill="#4a2e1d" />
                {/* Big shine */}
                <circle cx="144" cy="94" r="5" fill="#ffffff" />
                {/* Small shine */}
                <circle cx="153" cy="105" r="2.2" fill="#ffffff" />
              </g>

              {/* Cute upper eyelashes */}
              <path d="M 78 92 Q 92 84 106 90" stroke="#261b14" strokeWidth="2.5" strokeLinecap="round" fill="none" />
              <path d="M 134 90 Q 148 84 162 92" stroke="#261b14" strokeWidth="2.5" strokeLinecap="round" fill="none" />
            </g>
          ) : (
            /* Closed Happy Shy Eyes (^ ^) when covering */
            <g className="cat-eyes-closed">
              <path
                d="M 80 102 Q 92 90 104 102"
                stroke="#261b14"
                strokeWidth="3.5"
                strokeLinecap="round"
                fill="none"
              />
              <path
                d="M 136 102 Q 148 90 160 102"
                stroke="#261b14"
                strokeWidth="3.5"
                strokeLinecap="round"
                fill="none"
              />
            </g>
          )}

          {/* ---------- Cute Nose & Mouth ---------- */}
          <g className="cat-muzzle">
            {/* Pink triangular nose */}
            <path
              d="M 115 113 Q 120 111 125 113 Q 120 119 115 113 Z"
              fill="#f43f5e"
            />
            {/* Cat mouth :3 */}
            <path
              d="M 111 119 Q 115 125 120 120 Q 125 125 129 119"
              stroke="#261b14"
              strokeWidth="2.2"
              strokeLinecap="round"
              fill="none"
            />
            {/* Cute Little Tongue Peeking */}
            <path
              d="M 116 122 Q 120 131 124 122 Z"
              fill="#fb7185"
              stroke="#e11d48"
              strokeWidth="1.2"
            />
          </g>
        </g>

        {/* ---------- Cute Paws (Over Card Border) ---------- */}
        {/* Left Paw */}
        <g className={`cat-paw cat-paw-left ${isCoveringEyes ? "is-covering" : ""} ${isPeeking ? "is-peeking" : ""}`}>
          <ellipse
            cx="84"
            cy="166"
            rx="18"
            ry="14"
            fill="#ffffff"
            stroke="#d1d5db"
            strokeWidth="2"
          />
          {/* Paw toe lines */}
          <path d="M 78 160 L 78 174" stroke="#9ca3af" strokeWidth="1.8" strokeLinecap="round" />
          <path d="M 88 160 L 88 174" stroke="#9ca3af" strokeWidth="1.8" strokeLinecap="round" />
          {/* Subtle soft pink pad hint */}
          <ellipse cx="83" cy="172" rx="4" ry="2.5" fill="#fbcfe8" />
        </g>

        {/* Right Paw */}
        <g className={`cat-paw cat-paw-right ${isCoveringEyes ? "is-covering" : ""} ${isPeeking ? "is-peeking" : ""}`}>
          <ellipse
            cx="156"
            cy="166"
            rx="18"
            ry="14"
            fill="#ffffff"
            stroke="#d1d5db"
            strokeWidth="2"
          />
          {/* Paw toe lines */}
          <path d="M 150 160 L 150 174" stroke="#9ca3af" strokeWidth="1.8" strokeLinecap="round" />
          <path d="M 160 160 L 160 174" stroke="#9ca3af" strokeWidth="1.8" strokeLinecap="round" />
          {/* Subtle soft pink pad hint */}
          <ellipse cx="155" cy="172" rx="4" ry="2.5" fill="#fbcfe8" />
        </g>
      </svg>
    </div>
  );
}

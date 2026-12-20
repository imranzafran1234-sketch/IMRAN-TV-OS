interface ImranLogoProps {
  size?: number;
  className?: string;
}

export function ImranLogo({ size = 36, className = "" }: ImranLogoProps) {
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 48 48"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      className={className}
      aria-hidden="true"
    >
      <defs>
        <linearGradient id="imranLogoGrad" x1="4" y1="4" x2="44" y2="44" gradientUnits="userSpaceOnUse">
          <stop offset="0%" stopColor="var(--tv-accent-2)" />
          <stop offset="52%" stopColor="var(--tv-accent)" />
          <stop offset="100%" stopColor="var(--tv-accent-3)" />
        </linearGradient>
      </defs>
      <rect
        x="3"
        y="3"
        width="42"
        height="42"
        rx="13"
        fill="rgba(7, 14, 28, 0.92)"
        stroke="url(#imranLogoGrad)"
        strokeWidth="2"
      />
      <path d="M17 14H31" stroke="url(#imranLogoGrad)" strokeWidth="3" strokeLinecap="round" />
      <path d="M24 14V34" stroke="#F8FAFC" strokeWidth="3.2" strokeLinecap="round" />
      <path d="M17 34H31" stroke="url(#imranLogoGrad)" strokeWidth="3" strokeLinecap="round" />
      <path d="M10 24H13.5" stroke="rgba(148,163,184,0.45)" strokeWidth="2" strokeLinecap="round" />
      <path d="M34.5 24H38" stroke="rgba(148,163,184,0.45)" strokeWidth="2" strokeLinecap="round" />
    </svg>
  );
}

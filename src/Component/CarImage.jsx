import { useState } from "react";

const CarImage = ({
  src,
  alt,
  className = "",
  width,
  height,
  loading = "lazy",
  ...props
}) => {
  const [hasError, setHasError] = useState(false);

  if (!src || hasError) {
    return (
      <div
        className={`car-image car-image--fallback ${className}`}
        role="img"
        aria-label={alt || "Vehicle image unavailable"}
        style={{ aspectRatio: width && height ? `${width} / ${height}` : undefined }}
      >
        <i className="bi bi-car-front" aria-hidden="true" />
      </div>
    );
  }

  return (
    <img
      className={`car-image ${className}`}
      src={src}
      alt={alt}
      width={width}
      height={height}
      loading={loading}
      decoding="async"
      onError={() => setHasError(true)}
      {...props}
    />
  );
};

export default CarImage;

import { useEffect, useMemo, useState } from "react";
import { Link, useLocation, useNavigate, useParams } from "react-router-dom";
import { useInventory } from "../Context/inventoryContextState";
import { useAuth } from "../Context/authContextState";
import apiClient, { getApiErrorMessage } from "../api/client";
import CarImage from "../Component/CarImage";
import "../Css/CarDetails.css";

const CarDetails = () => {
  const { addToInventory } = useInventory();
  const { user } = useAuth();
  const { id } = useParams();
  const navigate = useNavigate();
  const location = useLocation();
  const [car, setCar] = useState(null);
  const [loadedId, setLoadedId] = useState(null);
  const [isAdding, setIsAdding] = useState(false);
  const [error, setError] = useState("");
  const [activeImage, setActiveImage] = useState(0);
  const [isFullscreen, setIsFullscreen] = useState(false);
  const [touchStart, setTouchStart] = useState(null);
  const isLoading = loadedId !== id;

  useEffect(() => {
    let active = true;

    apiClient
      .get(`/cars/${id}`)
      .then(({ data }) => {
        if (active) {
          setCar(data);
          setActiveImage(0);
          setError("");
          setLoadedId(id);
        }
      })
      .catch((requestError) => {
        if (active) {
          setCar(null);
          setLoadedId(id);
          setError(getApiErrorMessage(requestError, "Unable to load this car."));
        }
      })

    return () => {
      active = false;
    };
  }, [id]);

  useEffect(() => {
    if (!user || !car) return;

    const key = `autokart:recentlyViewed:${user.id}`;
    const viewed = localStorage.getItem(key) || "";
    const ids = viewed ? viewed.split(",").filter(Boolean) : [];
    const updated = [String(car.id), ...ids.filter((carId) => carId !== String(car.id))]
      .slice(0, 20);
    localStorage.setItem(key, updated.join(","));
  }, [car, user]);

  useEffect(() => {
    if (!isFullscreen) return undefined;
    const handleKeyDown = (event) => {
      if (event.key === "Escape") setIsFullscreen(false);
    };
    window.addEventListener("keydown", handleKeyDown);
    return () => window.removeEventListener("keydown", handleKeyDown);
  }, [isFullscreen]);

  const handleAddToInventory = async () => {
    if (!user) {
      navigate("/login", { state: { from: location } });
      return;
    }

    setIsAdding(true);
    setError("");
    const result = await addToInventory(car);
    setIsAdding(false);
    if (!result.success) setError(result.message);
    else setError("Car added to your inventory.");
  };

  const handleReserve = async () => {
    if (!user) {
      navigate("/login", { state: { from: location } });
      return;
    }

    setIsAdding(true);
    setError("");
    const result = await addToInventory(car);
    setIsAdding(false);
    if (!result.success) {
      setError(result.message);
      return;
    }
    navigate("/payment");
  };

  const galleryImages = useMemo(
    () => (car?.img?.filter(Boolean).length ? car.img.filter(Boolean) : [""]),
    [car],
  );

  const showPreviousImage = () => {
    setActiveImage((current) =>
      (current - 1 + galleryImages.length) % galleryImages.length,
    );
  };

  const showNextImage = () => {
    setActiveImage((current) => (current + 1) % galleryImages.length);
  };

  const handleTouchEnd = (event) => {
    if (touchStart === null) return;
    const distance = touchStart - event.changedTouches[0].clientX;
    if (Math.abs(distance) > 45) {
      distance > 0 ? showNextImage() : showPreviousImage();
    }
    setTouchStart(null);
  };

  if (isLoading) {
    return (
      <div className="container text-center py-5" role="status">
        Loading car details...
      </div>
    );
  }

  if (!car) {
    return (
      <div className="container text-center py-5">
        <h2>Car not found</h2>
        {error && <p className="text-danger" role="alert">{error}</p>}
      </div>
    );
  }

  return (
    <div className="container car-details-page">

      <div className="row g-5">

        {/* LEFT - IMAGE CAROUSEL */}
        <div className="col-lg-6">
          <div className="car-gallery">
            <div
              className="car-gallery__stage"
              onTouchStart={(event) => setTouchStart(event.touches[0].clientX)}
              onTouchEnd={handleTouchEnd}
            >
              <CarImage
                src={galleryImages[activeImage]}
                className="car-gallery__image"
                alt={`${car.name} - image ${activeImage + 1}`}
                width="960"
                height="640"
                loading="eager"
                fetchPriority="high"
              />
              {galleryImages.length > 1 && (
                <>
                  <button className="car-gallery__arrow car-gallery__arrow--prev" type="button" onClick={showPreviousImage} aria-label="Previous image">
                    <i className="bi bi-chevron-left" aria-hidden="true" />
                  </button>
                  <button className="car-gallery__arrow car-gallery__arrow--next" type="button" onClick={showNextImage} aria-label="Next image">
                    <i className="bi bi-chevron-right" aria-hidden="true" />
                  </button>
                  <span className="car-gallery__count">{activeImage + 1} / {galleryImages.length}</span>
                </>
              )}
              <button className="car-gallery__fullscreen" type="button" onClick={() => setIsFullscreen(true)} aria-label="View image fullscreen">
                <i className="bi bi-arrows-fullscreen" aria-hidden="true" />
              </button>
            </div>

            {galleryImages.length > 1 && (
              <div className="car-gallery__thumbs" aria-label="Vehicle image gallery">
                {galleryImages.map((image, index) => (
                  <button
                    key={`${image}-${index}`}
                    type="button"
                    className={index === activeImage ? "active" : ""}
                    onClick={() => setActiveImage(index)}
                    aria-label={`Show vehicle image ${index + 1}`}
                    aria-current={index === activeImage ? "true" : undefined}
                  >
                    <CarImage src={image} alt="" width="160" height="106" loading="lazy" />
                  </button>
                ))}
              </div>
            )}
          </div>
        </div>

        {/* RIGHT - CAR DETAILS */}
        <div className="col-lg-6">

          <div className="car-details-panel">

            <div className="car-details-panel__body">

              {error && (
                <div
                  className={`alert ${error.startsWith("Car added") ? "alert-success" : "alert-danger"}`}
                  role="status"
                >
                  {error}
                </div>
              )}

              <p className="home-eyebrow">Available vehicle</p>
              <h1 className="fw-bold mb-2">
                {car.name}
              </h1>

              <p className="car-details-subtitle">
                {car.year} <span /> {car.km.toLocaleString("en-IN")} km <span /> {car.owner}
              </p>

              <div className="car-details-price">
                <span>Asking price</span>
                <h2>₹{Number(car.price).toLocaleString("en-IN")}</h2>
                <small>Price displayed as listed</small>
              </div>

              <div className="car-details-specs">
                <h2>Vehicle overview</h2>
                <p>Key details to help you get to know this vehicle.</p>
                <div className="car-spec-grid">
                  <div className="car-spec">
                    <i className="bi bi-calendar3" aria-hidden="true" />
                    <span>Year</span>
                    <strong>{car.year}</strong>
                  </div>
                  <div className="car-spec">
                    <i className="bi bi-speedometer2" aria-hidden="true" />
                    <span>Mileage</span>
                    <strong>{car.km.toLocaleString("en-IN")} km</strong>
                  </div>
                  <div className="car-spec">
                    <i className="bi bi-person" aria-hidden="true" />
                    <span>Previous owner</span>
                    <strong>{car.owner}</strong>
                  </div>
                  <div className="car-spec">
                    <i className="bi bi-patch-check" aria-hidden="true" />
                    <span>Condition</span>
                    <strong>{car.condition}</strong>
                  </div>
                  <div className="car-spec">
                    <i className="bi bi-fuel-pump" aria-hidden="true" />
                    <span>Fuel</span>
                    <strong>{car.fuelType}</strong>
                  </div>
                  <div className="car-spec">
                    <i className="bi bi-gear" aria-hidden="true" />
                    <span>Transmission</span>
                    <strong>{car.transmission}</strong>
                  </div>
                </div>
              </div>

              <button
                className="btn btn-primary btn-lg w-100 mt-4 car-details-save"
                onClick={handleReserve}
                disabled={isAdding}
                type="button"
              >
                {isAdding ? "Preparing your selection..." : "Reserve & continue"}
                {!isAdding && <i className="bi bi-arrow-right ms-2" aria-hidden="true" />}
              </button>
              <button
                className="btn btn-outline-primary w-100 car-details-save-secondary"
                onClick={handleAddToInventory}
                disabled={isAdding}
                type="button"
              >
                <i className="bi bi-heart me-2" aria-hidden="true" />
                Save to my inventory
              </button>
              <p className="car-details-save-note">
                <i className="bi bi-heart me-1" aria-hidden="true" /> Keep this vehicle close while you explore.
              </p>

              <Link to="/contact" className="car-details-contact">
                Have a question? Contact our team <i className="bi bi-arrow-up-right ms-1" aria-hidden="true" />
              </Link>

            </div>

          </div>

        </div>

      </div>

      {isFullscreen && (
        <div className="car-fullscreen" role="dialog" aria-modal="true" aria-label={`${car.name} image gallery`}>
          <button className="car-fullscreen__close" type="button" onClick={() => setIsFullscreen(false)} aria-label="Close fullscreen image">
            <i className="bi bi-x-lg" aria-hidden="true" />
          </button>
          {galleryImages.length > 1 && (
            <button className="car-fullscreen__arrow car-fullscreen__arrow--prev" type="button" onClick={showPreviousImage} aria-label="Previous image">
              <i className="bi bi-chevron-left" aria-hidden="true" />
            </button>
          )}
          <CarImage
            src={galleryImages[activeImage]}
            className="car-fullscreen__image"
            alt={`${car.name} - enlarged image ${activeImage + 1}`}
            width="1600"
            height="1067"
            loading="eager"
          />
          {galleryImages.length > 1 && (
            <button className="car-fullscreen__arrow car-fullscreen__arrow--next" type="button" onClick={showNextImage} aria-label="Next image">
              <i className="bi bi-chevron-right" aria-hidden="true" />
            </button>
          )}
        </div>
      )}

    </div>
  );
};

export default CarDetails;

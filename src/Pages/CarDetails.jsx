import { useEffect, useState } from "react";
import { Link, useLocation, useNavigate, useParams } from "react-router-dom";
import { useInventory } from "../Context/inventoryContextState";
import { useAuth } from "../Context/authContextState";
import apiClient, { getApiErrorMessage } from "../api/client";
import CarImage from "../Component/CarImage";
import Carousel from "bootstrap/js/dist/carousel";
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
  const isLoading = loadedId !== id;

  useEffect(() => {
    const element = document.getElementById("carCarousel");
    if (!element) return undefined;

    const carousel = Carousel.getOrCreateInstance(element, { interval: false });
    return () => carousel.dispose();
  }, [car, id]);

  useEffect(() => {
    let active = true;

    apiClient
      .get(`/cars/${id}`)
      .then(({ data }) => {
        if (active) {
          setCar(data);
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

          <div
            id="carCarousel"
            className="carousel slide car-gallery"
          >

            {/* Indicators */}
            <div className="carousel-indicators">
              {(car.img || []).map((_, index) => (
                <button
                  key={index}
                  type="button"
                  data-bs-target="#carCarousel"
                  data-bs-slide-to={index}
                  className={index === 0 ? "active" : ""}
                  aria-label={`Show vehicle image ${index + 1}`}
                ></button>
              ))}
            </div>

            {/* Images */}
            <div className="carousel-inner">

              {(car.img || []).map((image, index) => (
                <div
                  key={index}
                  className={`carousel-item ${
                    index === 0 ? "active" : ""
                  }`}
                >
                  <CarImage
                    src={image}
                    className="car-gallery__image"
                    alt={car.name}
                    width="960"
                    height="640"
                    loading={index === 0 ? "eager" : "lazy"}
                    fetchPriority={index === 0 ? "high" : "auto"}
                  />
                </div>
              ))}
              {(!car.img || car.img.length === 0) && (
                <div className="carousel-item active">
                  <CarImage src="" alt={`${car.name} image unavailable`} className="car-gallery__image" width="960" height="640" />
                </div>
              )}
            </div>

            {/* Previous */}
            <button
              className="carousel-control-prev"
              type="button"
              data-bs-target="#carCarousel"
              data-bs-slide="prev"
            >
              <span className="carousel-control-prev-icon"></span>
            </button>

            {/* Next */}
            <button
              className="carousel-control-next"
              type="button"
              data-bs-target="#carCarousel"
              data-bs-slide="next"
            >
              <span className="carousel-control-next-icon"></span>
            </button>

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
                onClick={handleAddToInventory}
                disabled={isAdding}
                type="button"
              >
                {isAdding ? "Adding to your inventory..." : "Save to my inventory"}
                {!isAdding && <i className="bi bi-arrow-right ms-2" aria-hidden="true" />}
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

    </div>
  );
};

export default CarDetails;

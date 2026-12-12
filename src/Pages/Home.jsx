import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import apiClient, { getApiErrorMessage } from "../api/client";
import CarImage from "../Component/CarImage";
import "../Css/Home.css";

const formatPrice = (price) =>
  `₹${Number(price || 0).toLocaleString("en-IN")}`;

const Home = () => {
  const navigate = useNavigate();
  const [featuredCars, setFeaturedCars] = useState([]);
  const [search, setSearch] = useState("");
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;

    apiClient
      .get("/cars")
      .then(({ data }) => {
        if (active) setFeaturedCars(data.slice(0, 4));
      })
      .catch((requestError) => {
        if (active) {
          setError(getApiErrorMessage(requestError, "Unable to load vehicles."));
        }
      })
      .finally(() => {
        if (active) setIsLoading(false);
      });

    return () => {
      active = false;
    };
  }, []);

  const submitSearch = (event) => {
    event.preventDefault();
    const query = search.trim();
    navigate(query ? `/cars?search=${encodeURIComponent(query)}` : "/cars");
  };

  return (
    <main>
      <section className="home-hero">
        <img
          className="home-hero__image"
          src="https://images.unsplash.com/photo-1492144534655-ae79c964c9d7?auto=format&fit=crop&w=2000&q=80"
          srcSet="https://images.unsplash.com/photo-1492144534655-ae79c964c9d7?auto=format&fit=crop&w=960&q=75 960w, https://images.unsplash.com/photo-1492144534655-ae79c964c9d7?auto=format&fit=crop&w=2000&q=80 2000w"
          sizes="100vw"
          alt=""
          width="2000"
          height="1125"
          fetchPriority="high"
          decoding="async"
        />
        <div className="home-hero__shade" />
        <div className="container home-hero__content">
          <p className="home-eyebrow">A better way to find your next car</p>
          <h1>Find the car that<br />moves you.</h1>
          <p className="home-hero__copy">
            A considered collection of pre-owned cars, with the details you need
            to make your next move confidently.
          </p>
          <div className="home-hero__actions">
            <Link to="/cars" className="btn btn-primary btn-lg">
              Explore the collection <i className="bi bi-arrow-right ms-2" aria-hidden="true" />
            </Link>
            <Link to="/services" className="home-hero__secondary">
              Discover our services <i className="bi bi-arrow-up-right ms-1" aria-hidden="true" />
            </Link>
          </div>
          <form className="home-search" onSubmit={submitSearch} role="search">
            <label className="visually-hidden" htmlFor="home-car-search">Search vehicles</label>
            <i className="bi bi-search" aria-hidden="true" />
            <input
              id="home-car-search"
              type="search"
              placeholder="Search by car name"
              value={search}
              onChange={(event) => setSearch(event.target.value)}
            />
            <button type="submit" className="btn btn-primary">Find a car</button>
          </form>
        </div>
        <div className="home-hero__note">
          <span className="home-hero__note-line" />
          <span>Thoughtfully selected. Ready for the road.</span>
        </div>
      </section>

      <section className="home-collection section-pad">
        <div className="container">
          <div className="home-section-heading">
            <div>
              <p className="home-eyebrow">The AutoKart collection</p>
              <h2>Considered cars.<br className="d-sm-none" /> Confident choices.</h2>
              <p>Explore vehicles currently available from our collection.</p>
            </div>
            <Link to="/cars" className="home-text-link">
              View all vehicles <i className="bi bi-arrow-up-right" aria-hidden="true" />
            </Link>
          </div>

          {error && <div className="alert alert-danger" role="alert">{error}</div>}
          {isLoading && (
            <div className="row g-4" aria-label="Loading available vehicles" role="status">
              {Array.from({ length: 4 }, (_, index) => (
                <div className="col-12 col-sm-6 col-lg-3" key={index}>
                  <div className="vehicle-card vehicle-card--skeleton">
                    <div className="skeleton vehicle-card__skeleton-image" />
                    <div className="vehicle-card__body">
                      <div className="skeleton vehicle-card__skeleton-line" />
                      <div className="skeleton vehicle-card__skeleton-line vehicle-card__skeleton-line--short" />
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}
          {!isLoading && !error && featuredCars.length === 0 && (
            <div className="home-empty">
              <i className="bi bi-car-front" aria-hidden="true" />
              <h3>Our next collection is on its way.</h3>
              <p>Check back soon to discover available vehicles.</p>
            </div>
          )}
          {!isLoading && featuredCars.length > 0 && (
            <div className="row g-4">
              {featuredCars.map((car) => (
                <div className="col-12 col-sm-6 col-lg-3" key={car.id}>
                  <article className="vehicle-card">
                    <Link
                      to={`/cardetails/${car.id}`}
                      className="vehicle-card__image-link"
                      aria-label={`View ${car.name}`}
                    >
                      <CarImage
                        src={car.img?.[0]}
                        alt={car.name}
                        className="vehicle-card__image"
                        width="640"
                        height="420"
                      />
                      <span className="vehicle-card__image-arrow" aria-hidden="true">
                        <i className="bi bi-arrow-up-right" />
                      </span>
                    </Link>
                    <div className="vehicle-card__body">
                      <div className="vehicle-card__meta">
                        <span>{car.year}</span>
                        {car.fuelType && <span>{car.fuelType}</span>}
                      </div>
                      <h3><Link to={`/cardetails/${car.id}`}>{car.name}</Link></h3>
                      <div className="vehicle-card__footer">
                        <strong>{formatPrice(car.price)}</strong>
                        <span>{car.km?.toLocaleString("en-IN")} km</span>
                      </div>
                    </div>
                  </article>
                </div>
              ))}
            </div>
          )}
        </div>
      </section>

      <section className="home-approach section-pad">
        <div className="container">
          <div className="row align-items-end g-4">
            <div className="col-lg-5">
              <p className="home-eyebrow">The AutoKart difference</p>
              <h2>Every detail.<br />Out in the open.</h2>
            </div>
            <div className="col-lg-5 ms-lg-auto">
              <p className="home-approach__intro">
                Make a decision at your own pace with clear vehicle information,
                straightforward pricing and a team ready to help.
              </p>
            </div>
          </div>
          <div className="row g-4 mt-4">
            <div className="col-md-4">
              <article className="approach-card">
                <span className="approach-card__number">01</span>
                <i className="bi bi-card-checklist" aria-hidden="true" />
                <h3>Know what you’re viewing</h3>
                <p>Review year, mileage, condition and vehicle specifications before you enquire.</p>
              </article>
            </div>
            <div className="col-md-4">
              <article className="approach-card">
                <span className="approach-card__number">02</span>
                <i className="bi bi-heart" aria-hidden="true" />
                <h3>Keep your shortlist close</h3>
                <p>Save vehicles to your personal inventory and revisit them whenever you like.</p>
              </article>
            </div>
            <div className="col-md-4">
              <article className="approach-card">
                <span className="approach-card__number">03</span>
                <i className="bi bi-chat-dots" aria-hidden="true" />
                <h3>Get help when you need it</h3>
                <p>Our team can help with your questions, services and the next step in your journey.</p>
              </article>
            </div>
          </div>
        </div>
      </section>

      <section className="home-cta">
        <div className="container home-cta__inner">
          <div>
            <p className="home-eyebrow">Your next drive starts here</p>
            <h2>Let’s find your kind of car.</h2>
            <p>Take a look through the collection or talk with our team.</p>
          </div>
          <div className="home-cta__actions">
            <Link to="/cars" className="btn btn-light">Browse vehicles</Link>
            <Link to="/contact" className="home-cta__contact">Talk to us <i className="bi bi-arrow-right ms-2" aria-hidden="true" /></Link>
          </div>
        </div>
      </section>
    </main>
  );
};

export default Home;

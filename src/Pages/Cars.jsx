import { useEffect, useRef, useState } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import apiClient, { getApiErrorMessage } from "../api/client";
import CarImage from "../Component/CarImage";
import "../Css/Cars.css";

const Cars = () => {
  const navigate = useNavigate();
  const [searchParams, setSearchParams] = useSearchParams();

  const search = searchParams.get("search") || "";
  const hasInitialSearch = useRef(Boolean(searchParams.get("search")));
  const [priceFilter, setPriceFilter] = useState("all");
  const [yearFilter, setYearFilter] = useState("all");
  const [sort, setSort] = useState("default");
  const [currentPage, setCurrentPage] = useState(1);
  const [cars, setCars] = useState([]);
  const [years, setYears] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState("");
  const [filterOptionsError, setFilterOptionsError] = useState("");

  const carsPerPage = 8;

  useEffect(() => {
    let active = true;
    const controller = new AbortController();
    const timeout = window.setTimeout(() => {
      const params = {};
      if (search.trim()) params.search = search.trim();
      if (yearFilter !== "all") params.year = Number(yearFilter);
      if (sort !== "default") params.sort = sort;

      if (priceFilter === "under5") {
        params.maxPrice = 499999;
      } else if (priceFilter === "5to10") {
        params.minPrice = 500000;
        params.maxPrice = 1000000;
      } else if (priceFilter === "10to15") {
        params.minPrice = 1000001;
        params.maxPrice = 1500000;
      } else if (priceFilter === "above15") {
        params.minPrice = 1500001;
      }

      setIsLoading(true);
      setError("");
      apiClient
        .get("/cars", { params, signal: controller.signal })
        .then(({ data }) => {
          if (active) {
            setCars(data);
            if (!search.trim() && priceFilter === "all" && yearFilter === "all" && sort === "default") {
              setYears([...new Set(data.map((car) => car.year))].sort((a, b) => b - a));
            }
          }
        })
        .catch((requestError) => {
          if (active && requestError.code !== "ERR_CANCELED") {
            setError(
              getApiErrorMessage(requestError, "Unable to load cars."),
            );
          }
        })
        .finally(() => {
          if (active) setIsLoading(false);
        });
    }, 250);

    return () => {
      active = false;
      window.clearTimeout(timeout);
      controller.abort();
    };
  }, [search, priceFilter, yearFilter, sort]);

  useEffect(() => {
    if (!hasInitialSearch.current) return undefined;
    let active = true;

    apiClient
      .get("/cars")
      .then(({ data }) => {
        if (active) {
          setYears([...new Set(data.map((car) => car.year))].sort((a, b) => b - a));
          setFilterOptionsError("");
        }
      })
      .catch((requestError) => {
        if (active) {
          setFilterOptionsError(
            getApiErrorMessage(requestError, "Unable to load car filter options."),
          );
        }
      });

    return () => {
      active = false;
    };
  }, []);

  const filteredCars = cars;

  // Pagination
  const totalPages = Math.ceil(filteredCars.length / carsPerPage);

  const startIndex = (currentPage - 1) * carsPerPage;

  const currentCars = filteredCars.slice(startIndex, startIndex + carsPerPage);

  // Search
  const handleSearch = (e) => {
    const value = e.target.value;
    setSearchParams((currentParams) => {
      const nextParams = new URLSearchParams(currentParams);
      if (value) nextParams.set("search", value);
      else nextParams.delete("search");
      return nextParams;
    }, { replace: true });
    setCurrentPage(1);
  };

  // Filter
  const handlePriceFilter = (e) => {
    setPriceFilter(e.target.value);
    setCurrentPage(1);
  };

  const handleYearFilter = (e) => {
    setYearFilter(e.target.value);
    setCurrentPage(1);
  };

  // Sort
  const handleSort = (e) => {
    setSort(e.target.value);
    setCurrentPage(1);
  };

  // Reset
  const resetFilters = () => {
    setSearchParams((currentParams) => {
      const nextParams = new URLSearchParams(currentParams);
      nextParams.delete("search");
      return nextParams;
    }, { replace: true });
    setPriceFilter("all");
    setYearFilter("all");
    setSort("default");
    setCurrentPage(1);
  };

  return (
    <>
      <div className="container cars-page">
        {/* ================= HEADING ================= */}

        <div className="cars-heading">
          <div>
            <p className="home-eyebrow">The AutoKart collection</p>
            <h1>Find your next car.</h1>
            <p>Explore available vehicles and compare the details that matter.</p>
          </div>
          <span className="cars-heading__mark" aria-hidden="true"><i className="bi bi-car-front" /></span>
        </div>

        {/* ================= SEARCH & FILTER ================= */}

        <div className="cars-filters">
          <div className="cars-filters__title">
            <div>
              <span className="cars-filters__icon"><i className="bi bi-sliders" aria-hidden="true" /></span>
              <strong>Refine your search</strong>
            </div>
            <button
              className="btn btn-link btn-sm"
              onClick={resetFilters}
              type="button"
            >
              Clear filters
            </button>
          </div>
          <div className="cars-filters__body">
            <div className="row g-3">
              {/* Search */}

              <div className="col-lg-4">
                <label className="form-label fw-semibold" htmlFor="cars-search">Search</label>

                <input
                  id="cars-search"
                  type="text"
                  className="form-control"
                  placeholder="Try a car name"
                  aria-label="Search car name"
                  value={search}
                  onChange={handleSearch}
                />
              </div>

              {/* Price */}

              <div className="col-lg-3">
                <label className="form-label fw-semibold" htmlFor="cars-price">Price</label>

                <select
                  id="cars-price"
                  className="form-select"
                  value={priceFilter}
                  onChange={handlePriceFilter}
                >
                  <option value="all">All Prices</option>

                  <option value="under5">Under ₹5 Lakh</option>

                  <option value="5to10">₹5 - ₹10 Lakh</option>

                  <option value="10to15">₹10 - ₹15 Lakh</option>

                  <option value="above15">Above ₹15 Lakh</option>
                </select>
              </div>

              {/* Year */}

              <div className="col-lg-2">
                <label className="form-label fw-semibold" htmlFor="cars-year">Year</label>

                <select
                  id="cars-year"
                  className="form-select"
                  value={yearFilter}
                  onChange={handleYearFilter}
                >
                  <option value="all">All Years</option>

                  {years.map((year) => (
                    <option key={year} value={year}>
                      {year}
                    </option>
                  ))}
                </select>
              </div>

              {/* Sort */}

              <div className="col-lg-3">
                <label className="form-label fw-semibold" htmlFor="cars-sort">Sort By</label>

                <select
                  id="cars-sort"
                  className="form-select"
                  value={sort}
                  onChange={handleSort}
                >
                  <option value="default">Default</option>

                  <option value="priceLow">Price: Low to High</option>

                  <option value="priceHigh">Price: High to Low</option>

                  <option value="newest">Year: Newest First</option>

                  <option value="oldest">Year: Oldest First</option>
                </select>
              </div>
            </div>

          </div>
        </div>

        {/* ================= RESULT COUNT ================= */}

        <div className="d-flex justify-content-between align-items-center mb-4">
          <p className="cars-result-count">
            <strong>{filteredCars.length}</strong> vehicles available
          </p>
          {isLoading && <span className="cars-updating"><span className="spinner-border spinner-border-sm" role="status" /> Updating results</span>}
        </div>

        {error && (
          <div className="alert alert-danger" role="alert">
            {error}
          </div>
        )}
        {filterOptionsError && !error && (
          <div className="alert alert-warning" role="status">
            {filterOptionsError}
          </div>
        )}

        {/* ================= CAR GRID ================= */}

        {!error && (isLoading || currentCars.length > 0) && (
        <div className="row g-4">
          {(isLoading ? Array.from({ length: 4 }, (_, index) => ({ id: `loading-${index}`, loading: true })) : currentCars).map((car) => (
            <div key={car.id} className="col-12 col-sm-6 col-md-4 col-lg-3">
              {car.loading ? (
                <div className="vehicle-card vehicle-card--skeleton" role="status" aria-label="Loading vehicle">
                  <div className="skeleton vehicle-card__skeleton-image" />
                  <div className="vehicle-card__body">
                    <div className="skeleton vehicle-card__skeleton-line" />
                    <div className="skeleton vehicle-card__skeleton-line vehicle-card__skeleton-line--short" />
                  </div>
                </div>
              ) : (
                <article className="vehicle-card">
                  <button
                    className="vehicle-card__image-link"
                    onClick={() => navigate(`/cardetails/${car.id}`)}
                    aria-label={`View ${car.name}`}
                    type="button"
                  >
                    <CarImage
                      src={car.img?.[0]}
                      alt={car.name}
                      className="vehicle-card__image"
                      width="640"
                      height="420"
                    />
                    <span className="vehicle-card__image-arrow" aria-hidden="true"><i className="bi bi-arrow-up-right" /></span>
                  </button>
                  <div className="vehicle-card__body">
                    <div className="vehicle-card__meta">
                      <span>{car.year}</span>
                      {car.fuelType && <span>{car.fuelType}</span>}
                      {car.transmission && <span>{car.transmission}</span>}
                    </div>
                    <h2><button type="button" onClick={() => navigate(`/cardetails/${car.id}`)}>{car.name}</button></h2>
                    <div className="vehicle-card__footer">
                      <strong>₹{Number(car.price).toLocaleString("en-IN")}</strong>
                      <span>{car.km?.toLocaleString("en-IN")} km</span>
                    </div>
                    <button className="btn btn-outline-primary w-100 mt-3" onClick={() => navigate(`/cardetails/${car.id}`)}>
                      View details <i className="bi bi-arrow-right ms-1" aria-hidden="true" />
                    </button>
                  </div>
                </article>
              )}
              </div>
          ))}
        </div>
        )}

        {/* ================= NO RESULTS ================= */}

        {!isLoading && !error && filteredCars.length === 0 && (
          <div className="cars-empty">
            <i className="bi bi-search" aria-hidden="true" />
            <h2>No vehicles match your search</h2>
            <p>Try adjusting your search or filters to explore more of the collection.</p>
            <button className="btn btn-outline-primary" onClick={resetFilters}>Clear all filters</button>
          </div>
        )}

        {/* ================= PAGINATION ================= */}

        {totalPages > 1 && (
          <nav className="mt-5">
            <ul className="pagination justify-content-center">
              {Array.from({ length: totalPages }, (_, index) => index + 1).map(
                (page) => (
                  <li
                    key={page}
                    className={`page-item ${
                      currentPage === page ? "active" : ""
                    }`}
                  >
                    <button
                      type="button"
                      aria-current={currentPage === page ? "page" : undefined}
                      className="page-link"
                      onClick={() => setCurrentPage(page)}
                    >
                      {page}
                    </button>
                  </li>
                ),
              )}
            </ul>
          </nav>
        )}
      </div>
    </>
  );
};

export default Cars;

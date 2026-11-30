import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useInventory } from "../Context/inventoryContextState";
import apiClient, { getApiErrorMessage } from "../api/client";

const Payment = () => {
  const { inventory, isLoading, error: inventoryError, clearInventory } =
    useInventory();
  const navigate = useNavigate();
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [error, setError] = useState("");

  const totalAmount = inventory.reduce(
    (total, car) => total + car.price,
    0
  );

  const handlePayment = async () => {
    setIsSubmitting(true);
    setError("");
    try {
      await apiClient.post("/bookings/checkout");
      clearInventory();
      navigate("/");
    } catch (requestError) {
      setError(
        getApiErrorMessage(requestError, "Unable to complete your booking."),
      );
    } finally {
      setIsSubmitting(false);
    }
  };

  if (isLoading) {
    return (
      <div className="container text-center py-5" role="status">
        Loading your selected cars...
      </div>
    );
  }

  if (inventory.length === 0) {
    return (
      <div className="container text-center py-5">
        <h2 className="fw-bold">
          No Cars Selected
        </h2>

        <p className="text-muted">
          Please add a car to your inventory first.
        </p>

        <Link to="/cars" className="btn btn-primary">
          Browse Cars
        </Link>
      </div>
    );
  }

  return (
    <div className="container py-5">

      <div className="row justify-content-center">

        <div className="col-lg-7">

          <div className="card shadow border-0">

            <div className="card-body p-4">

              <h2 className="fw-bold mb-4">
                Payment
              </h2>

              <h5 className="fw-bold mb-3">
                Selected Cars
              </h5>

              {inventory.map((car) => (
                <div
                  key={car.id}
                  className="d-flex justify-content-between border-bottom py-3"
                >
                  <div>
                    <strong>{car.name}</strong>

                    <small className="text-muted d-block">
                      {car.year}
                    </small>
                  </div>

                  <strong>
                    ₹{car.price.toLocaleString("en-IN")}
                  </strong>
                </div>
              ))}

              <div className="d-flex justify-content-between mt-4">

                <h5 className="fw-bold">
                  Total Amount
                </h5>

                <h4 className="fw-bold text-primary">
                  ₹{totalAmount.toLocaleString("en-IN")}
                </h4>

              </div>

              <hr />

              <h5 className="fw-bold mb-3">
                Booking Confirmation
              </h5>

              <p className="text-muted">
                Confirming creates your booking. Online card payments are not
                currently processed.
              </p>

              {(error || inventoryError) && (
                <div className="alert alert-danger" role="alert">
                  {error || inventoryError}
                </div>
              )}

              <button
                className="btn btn-success btn-lg w-100 mt-2"
                onClick={handlePayment}
                disabled={isSubmitting}
              >
                {isSubmitting
                  ? "Confirming..."
                  : `Confirm Booking · ₹${totalAmount.toLocaleString("en-IN")}`}
              </button>

            </div>

          </div>

        </div>

      </div>

    </div>
  );
};

export default Payment;
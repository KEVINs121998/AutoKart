import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useInventory } from "../Context/inventoryContextState";
import apiClient, { getApiErrorMessage } from "../api/client";

const loadRazorpayScript = () =>
  new Promise((resolve) => {
    if (window.Razorpay) {
      resolve(true);
      return;
    }

    const script = document.createElement("script");
    script.src = "https://checkout.razorpay.com/v1/checkout.js";
    script.onload = () => resolve(Boolean(window.Razorpay));
    script.onerror = () => resolve(false);
    document.body.appendChild(script);
  });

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
      const scriptLoaded = await loadRazorpayScript();
      if (!scriptLoaded) {
        throw new Error("Unable to load Razorpay Checkout. Please try again.");
      }

      const { data: order } = await apiClient.post("/payments/orders");
      const checkout = new window.Razorpay({
        key: order.keyId,
        amount: order.amount,
        currency: order.currency,
        name: "AutoKart",
        description: "Car booking payment",
        order_id: order.orderId,
        handler: async (payment) => {
          try {
            await apiClient.post("/payments/verify", {
              orderId: payment.razorpay_order_id,
              paymentId: payment.razorpay_payment_id,
              signature: payment.razorpay_signature,
            });
            clearInventory();
            navigate("/");
          } catch (requestError) {
            setError(
              getApiErrorMessage(
                requestError,
                "Unable to verify your Razorpay payment.",
              ),
            );
          } finally {
            setIsSubmitting(false);
          }
        },
        modal: {
          ondismiss: () => setIsSubmitting(false),
        },
      });

      checkout.on("payment.failed", (payment) => {
        setError(
          payment.error?.description ||
            "The payment could not be completed. Please try again.",
        );
        setIsSubmitting(false);
      });
      checkout.open();
    } catch (requestError) {
      setError(
        requestError instanceof Error && !requestError.response
          ? requestError.message
          : getApiErrorMessage(requestError, "Unable to start your payment."),
      );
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

              <h5 className="fw-bold mb-3">Secure Test Payment</h5>

              <p className="text-muted">
                Razorpay test mode is enabled. No real money will be charged.
              </p>

              {(error || inventoryError) && (
                <div className="alert alert-danger" role="alert">
                  {error || inventoryError}
                </div>
              )}

              <button
                className="btn btn-success btn-lg w-100 mt-2"
                onClick={handlePayment}
                disabled={isSubmitting || Boolean(inventoryError)}
              >
                {isSubmitting
                  ? "Starting payment..."
                  : `Pay with Razorpay · ₹${totalAmount.toLocaleString("en-IN")}`}
              </button>

            </div>

          </div>

        </div>

      </div>

    </div>
  );
};

export default Payment;
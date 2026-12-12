import { useEffect, useState } from "react";
import apiClient, { getApiErrorMessage } from "../../api/client";
import CarImage from "../../Component/CarImage";

const ManageSellRequests = () => {
  const [requests, setRequests] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    apiClient
      .get("/admin/sell-requests")
      .then(({ data }) => {
        if (active) setRequests(data);
      })
      .catch((requestError) => {
        if (active) {
          setError(
            getApiErrorMessage(requestError, "Unable to load sell requests."),
          );
        }
      })
      .finally(() => {
        if (active) setIsLoading(false);
      });

    return () => {
      active = false;
    };
  }, []);

  const handleStatus = async (id, status) => {
    setError("");
    try {
      const { data } = await apiClient.patch(
        `/admin/sell-requests/${id}/status`,
        { status },
      );
      setRequests((previous) =>
        previous.map((request) => (request.id === id ? data : request)),
      );
    } catch (requestError) {
      setError(
        getApiErrorMessage(requestError, "Unable to update sell request status."),
      );
    }
  };

  const handleDelete = async (id) => {
    if (!window.confirm("Are you sure you want to delete this request?")) {
      return;
    }

    setError("");
    try {
      await apiClient.delete(`/admin/sell-requests/${id}`);
      setRequests((previous) => previous.filter((request) => request.id !== id));
    } catch (requestError) {
      setError(getApiErrorMessage(requestError, "Unable to delete this request."));
    }
  };

  return (
    <div className="container py-4">
      {error && <div className="alert alert-danger" role="alert">{error}</div>}
      {isLoading && <div className="text-center py-4" role="status">Loading sell requests...</div>}
      <h2 className="fw-bold mb-4">Manage Sell Requests</h2>

      {!isLoading && !error && requests.length === 0 ? (
        <div className="alert alert-info">
          No sell requests available.
        </div>
      ) : (
        <div className="table-responsive">
          <table className="table table-bordered table-hover align-middle">
            <thead className="table-dark">
              <tr>
                <th>Car</th>
                <th>Seller</th>
                <th>Contact</th>
                <th>Details</th>
                <th>Expected Price</th>
                <th>Status</th>
                <th>Actions</th>
              </tr>
            </thead>

            <tbody>
              {requests.map((request) => (
                <tr key={request.id}>
                  {/* Car */}
                  <td>
                    {request.image && (
                      <CarImage
                        src={request.image}
                        alt={request.carName}
                        width="120"
                        height="75"
                        loading="lazy"
                        className="rounded mb-2"
                        style={{ objectFit: "cover" }}
                      />
                    )}

                    <div className="fw-bold">
                      {request.carName}
                    </div>

                    <small className="text-muted">
                      {request.year}
                    </small>
                  </td>

                  {/* Seller */}
                  <td>
                    <strong>
                      {request.customerName}
                    </strong>

                    <br />

                    <small>
                      {request.email}
                    </small>
                  </td>

                  {/* Contact */}
                  <td>
                    {request.phone || "N/A"}
                    <br />
                    <small>
                      {request.location}
                    </small>
                  </td>

                  {/* Car Details */}
                  <td>
                    <div>
                      <strong>KM:</strong> {request.km}
                    </div>

                    <div>
                      <strong>Owners:</strong>{" "}
                      {request.owners}
                    </div>

                    <div>
                      <strong>Condition:</strong>{" "}
                      {request.condition}
                    </div>

                    <div>
                      <strong>Transmission:</strong>{" "}
                      {request.transmission}
                    </div>

                    <div>
                      <strong>Fuel:</strong>{" "}
                      {request.fuelType}
                    </div>
                  </td>

                  {/* Price */}
                  <td>
                    ₹{Number(request.expectedPrice).toLocaleString(
                      "en-IN"
                    )}
                  </td>

                  {/* Status */}
                  <td>
                    <span
                      className={`badge ${
                        request.status === "Approved"
                          ? "bg-success"
                          : request.status === "Rejected"
                          ? "bg-danger"
                          : "bg-warning text-dark"
                      }`}
                    >
                      {request.status}
                    </span>
                  </td>

                  {/* Actions */}
                  <td>
                    <div className="d-flex flex-column gap-2">

                      {request.status === "Pending" && (
                        <>
                          <button
                            className="btn btn-success btn-sm"
                            onClick={() =>
                              handleStatus(
                                request.id,
                                "Approved"
                              )
                            }
                          >
                            Approve
                          </button>

                          <button
                            className="btn btn-danger btn-sm"
                            onClick={() =>
                              handleStatus(
                                request.id,
                                "Rejected"
                              )
                            }
                          >
                            Reject
                          </button>
                        </>
                      )}

                      <button
                        className="btn btn-outline-danger btn-sm"
                        onClick={() =>
                          handleDelete(request.id)
                        }
                      >
                        Delete
                      </button>

                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
};

export default ManageSellRequests;
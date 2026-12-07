import { useState } from "react";
import apiClient, { getApiErrorMessage } from "../api/client";
import "../Css/Contact.css";

const Contact = () => {
  const [formData, setFormData] = useState({
    name: "",
    email: "",
    phone: "",
    message: "",
  });
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [feedback, setFeedback] = useState({ type: "", message: "" });

  const handleChange = (event) => {
    setFormData((current) => ({
      ...current,
      [event.target.name]: event.target.value,
    }));
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    setIsSubmitting(true);
    setFeedback({ type: "", message: "" });
    try {
      await apiClient.post("/enquiries", formData);
      setFormData({ name: "", email: "", phone: "", message: "" });
      setFeedback({
        type: "success",
        message: "Your message has been sent successfully.",
      });
    } catch (requestError) {
      setFeedback({
        type: "danger",
        message: getApiErrorMessage(requestError, "Unable to send your message."),
      });
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="container py-5">

      {/* Page Heading */}
      <div className="text-center mb-5">
        <h1 className="fw-bold">Contact Us</h1>
        <p className="text-muted">
          Get in touch with us for any questions or enquiries
        </p>
      </div>

      <div className="row g-5">

        {/* Showroom Details */}
        <div className="col-md-6">

          <h3 className="fw-bold mb-4">
            Visit Our Showroom
          </h3>

          <p>
            We are always happy to help you find the right car.
            Visit our showroom or contact us using the details below.
          </p>

          <div className="mt-4">

            <h5 className="fw-bold">📍 Address</h5>
            <p className="text-muted">
              AutoKart Cars,<br />
              Link Road, Andheri West,<br />
              Mumbai, Maharashtra - 400053
            </p>

            <h5 className="fw-bold mt-4">📞 Phone</h5>
            <p className="text-muted">
              +91 98765 43210
            </p>

            <h5 className="fw-bold mt-4">✉️ Email</h5>
            <p className="text-muted">
              contact@AutoKart.com
            </p>

            <h5 className="fw-bold mt-4">🕒 Opening Hours</h5>
            <p className="text-muted">
              Monday - Saturday: 9:00 AM - 8:00 PM<br />
              Sunday: 10:00 AM - 6:00 PM
            </p>

          </div>

        </div>

        {/* Contact Form */}
        <div className="col-md-6">

          <div className="contact-form">

            <h3 className="fw-bold mb-4">
              Send Us a Message
            </h3>

            <form onSubmit={handleSubmit}>
              {feedback.message && (
                <div className={`alert alert-${feedback.type}`} role="status">
                  {feedback.message}
                </div>
              )}

              <div className="mb-3">
                <label className="form-label">
                  Full Name
                </label>

                <input
                  type="text"
                  name="name"
                  className="form-control"
                  placeholder="Enter your name"
                  value={formData.name}
                  onChange={handleChange}
                  minLength={2}
                  maxLength="100"
                  required
                />
              </div>

              <div className="mb-3">
                <label className="form-label">
                  Email
                </label>

                <input
                  type="email"
                  name="email"
                  className="form-control"
                  placeholder="Enter your email"
                  value={formData.email}
                  onChange={handleChange}
                  maxLength="150"
                  required
                />
              </div>

              <div className="mb-3">
                <label className="form-label">
                  Phone Number
                </label>

                <input
                  type="tel"
                  name="phone"
                  className="form-control"
                  placeholder="Enter your phone number"
                  value={formData.phone}
                  onChange={handleChange}
                  pattern="^$|^\+?[0-9][0-9 ()-]{6,17}[0-9]$"
                  title="Enter a valid phone number, including country code if needed."
                  maxLength="20"
                />
              </div>

              <div className="mb-3">
                <label className="form-label">
                  Message
                </label>

                <textarea
                  className="form-control"
                  rows="5"
                  placeholder="Write your message"
                  name="message"
                  value={formData.message}
                  onChange={handleChange}
                  minLength={10}
                  maxLength="3000"
                  required
                ></textarea>
              </div>

              <button
                type="submit"
                className="btn btn-primary"
                disabled={isSubmitting}
              >
                {isSubmitting ? "Sending..." : "Send Message"}
              </button>

            </form>

          </div>

        </div>

      </div>

    </div>
  );
};

export default Contact;
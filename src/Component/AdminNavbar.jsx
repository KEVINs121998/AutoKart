import { Link, NavLink, useNavigate } from "react-router-dom";
import Collapse from "bootstrap/js/dist/collapse";
import { useAuth } from "../Context/authContextState";
import "../Css/AdminNavbar.css";

const navigation = [
  { to: "/admin", label: "Overview", icon: "bi-grid-1x2", end: true },
  { to: "/admin/manage-cars", label: "Vehicles", icon: "bi-car-front" },
  { to: "/admin/manage-bookings", label: "Bookings", icon: "bi-calendar2-check" },
  { to: "/admin/manage-enquiries", label: "Enquiries", icon: "bi-chat-left-text" },
  { to: "/admin/manage-sell", label: "Sell requests", icon: "bi-tag" },
  { to: "/admin/manage-users", label: "Customers", icon: "bi-people" },
];

const AdminNavbar = () => {
  const navigate = useNavigate();
  const { user, logout } = useAuth();

  const handleLogout = async () => {
    const result = await logout();
    if (!result.success) window.alert(result.message);
    navigate("/login");
  };

  const closeNavbar = () => {
    const navbar = document.getElementById("adminNavLinks");
    if (navbar) Collapse.getOrCreateInstance(navbar).hide();
  };

  return (
    <aside className="admin-sidebar">
      <div className="admin-sidebar__top">
        <Link className="admin-brand" to="/admin" aria-label="AutoKart administration home">
          <span className="admin-brand__icon"><i className="bi bi-car-front-fill" aria-hidden="true" /></span>
          <span>Auto<span>Kart</span><small>DEALER PORTAL</small></span>
        </Link>
        <button
          className="admin-menu-toggle"
          type="button"
          data-bs-toggle="collapse"
          data-bs-target="#adminNavLinks"
          aria-controls="adminNavLinks"
          aria-expanded="false"
          aria-label="Toggle admin navigation"
        >
          <i className="bi bi-list" aria-hidden="true" />
        </button>
      </div>

      <p className="admin-sidebar__label">WORKSPACE</p>
      <nav className="admin-sidebar__nav collapse" id="adminNavLinks" aria-label="Admin navigation">
        {navigation.map((item) => (
          <NavLink
            key={item.to}
            to={item.to}
            end={item.end}
            onClick={closeNavbar}
            className={({ isActive }) => `admin-sidebar__link${isActive ? " active" : ""}`}
          >
            <i className={`bi ${item.icon}`} aria-hidden="true" />
            <span>{item.label}</span>
            {item.end && <i className="bi bi-chevron-right admin-sidebar__chevron" aria-hidden="true" />}
          </NavLink>
        ))}
      </nav>

      <div className="admin-sidebar__bottom">
        <div className="admin-profile">
          <span className="admin-profile__avatar"><i className="bi bi-person-fill" aria-hidden="true" /></span>
          <span className="admin-profile__info">
            <strong>{user?.name || "Administrator"}</strong>
            <small>Administrator</small>
          </span>
        </div>
        <Link to="/" className="admin-sidebar__store">
          <i className="bi bi-box-arrow-up-right" aria-hidden="true" />
          <span>View storefront</span>
        </Link>
        <button className="admin-sidebar__logout" onClick={handleLogout} type="button">
          <i className="bi bi-box-arrow-right" aria-hidden="true" />
          <span>Sign out</span>
        </button>
      </div>
    </aside>
  );
};

export default AdminNavbar;

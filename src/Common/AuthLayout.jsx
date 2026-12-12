import { Outlet } from 'react-router-dom'
import AdminNavbar from '../Component/AdminNavbar'
import ScrollToTop from '../Component/ScrollToTop'


const AuthLayout = () => {
  return (
    <div className="admin-app">
      <ScrollToTop />
      <AdminNavbar />
      <main className="admin-main">
        <Outlet />
      </main>
    </div>
  )
}

export default AuthLayout

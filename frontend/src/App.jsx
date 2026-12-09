import { Routes, Route, Navigate } from 'react-router-dom'
import LoginPage from './pages/LoginPage'
import RegisterPage from './pages/RegisterPage'
import DashboardPage from './pages/DashboardPage'
import AddDevice from './pages/AddDevice'
import MyDevice from './pages/MyDevice'
import DeviceDetail from './pages/DeviceDetail'
import EditDevicePage from "./pages/EdutDevicePage";

export default function App() {
    return (
        <Routes>
            <Route path="/" element={<Navigate to="/login" replace />} />
            <Route path="/login" element={<LoginPage />} />
            <Route path="/register" element={<RegisterPage />} />
            <Route path="/dashboard" element={<DashboardPage />} />
            <Route path="/devices" element={<MyDevice />} />
            <Route path="/devices/:id" element={<DeviceDetail />} />
            <Route path="/add-device" element={<AddDevice />} />
            <Route path="/edit-device/:id" element={<EditDevicePage />} />

        </Routes>
    )
}
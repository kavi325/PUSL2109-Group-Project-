import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import axios from "axios";

const api = axios.create({ baseURL: "http://localhost:8080/api" });

const statusColors: any = {
    REGISTERED: "#3b82f6",
    AWAITING_COLLECTION: "#f59e0b",
    IN_ASSESSMENT: "#a855f7",
    IN_REPAIR: "#ef4444",
    DONATED: "#10b981",
    HARVESTED: "#14b8a6",
    SENT_TO_RECYCLING: "#f97316",
    RECYCLED: "#22c55e",
    CLOSED: "#64748b",
};

export default function Devices() {
    const navigate = useNavigate();
    const [devices, setDevices] = useState<any[]>([]);
    const [searchType, setSearchType] = useState("");
    const [searchStatus, setSearchStatus] = useState("");

    const load = () => {
        api.get("/devices").then((res) => setDevices(res.data));
    };

    useEffect(() => { load(); }, []);

    const filtered = devices.filter((d) =>
        d.type?.toLowerCase().includes(searchType.toLowerCase()) &&
        d.status?.toLowerCase().includes(searchStatus.toLowerCase())
    );

    return (
        <div style={{ minHeight: "100vh", background: "#0f172a", padding: 24, fontFamily: "'Segoe UI', sans-serif" }}>
            <div style={{ maxWidth: 1000, margin: "0 auto" }}>
                <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
                    <div>
                        <p style={{ color: "#38bdf8", fontSize: 12, fontWeight: 700, letterSpacing: 1.5, margin: 0 }}>E-WASTE MANAGEMENT</p>
                        <h1 style={{ color: "white", margin: "8px 0 0", fontSize: 32 }}>My Devices</h1>
                        <p style={{ color: "#94a3b8", margin: "6px 0 0" }}>{filtered.length} devices found</p>
                    </div>
                    <button onClick={() => navigate("/add-device")} style={{ background: "#2563eb", color: "white", border: "none", padding: "12px 20px", borderRadius: 12, cursor: "pointer", fontWeight: 700 }}>+ Add Device</button>
                </div>

                <div style={{ display: "flex", gap: 12, marginTop: 24, background: "#1e293b", padding: 16, borderRadius: 14, border: "1px solid #334155" }}>
                    <input value={searchType} onChange={(e) => setSearchType(e.target.value)} placeholder="🔍 Search by type... e.g. Laptop" style={{ flex: 1, padding: 12, borderRadius: 10, border: "1px solid #475569", background: "#0f172a", color: "white", outline: "none" }} />
                    <input value={searchStatus} onChange={(e) => setSearchStatus(e.target.value)} placeholder="Search by status... e.g. IN_REPAIR" style={{ flex: 1, padding: 12, borderRadius: 10, border: "1px solid #475569", background: "#0f172a", color: "white", outline: "none" }} />
                </div>

                <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fill, minmax(300px, 1fr))", gap: 16, marginTop: 20 }}>
                    {filtered.map((d) => (
                        <div key={d.id} onClick={() => navigate(`/devices/${d.id}`)} style={{ background: "#1e293b", border: "1px solid #334155", borderRadius: 16, padding: 20, cursor: "pointer" }}>
                            <div style={{ display: "flex", justifyContent: "space-between", alignItems: "flex-start" }}>
                                <div>
                                    <h3 style={{ color: "white", margin: 0, fontSize: 19 }}>{d.brand} {d.model}</h3>
                                    <p style={{ color: "#94a3b8", margin: "6px 0 0", fontSize: 14 }}>{d.name} • {d.type}</p>
                                </div>
                                <span style={{ background: statusColors[d.status], color: "white", padding: "5px 12px", borderRadius: 20, fontSize: 11, fontWeight: 800 }}>{d.status}</span>
                            </div>
                            <p style={{ color: "#cbd5e1", fontSize: 14, margin: "14px 0 0", lineHeight: 1.5 }}>{d.description}</p>
                            <div style={{ display: "flex", justifyContent: "space-between", marginTop: 16, paddingTop: 14, borderTop: "1px solid #334155" }}>
                                <span style={{ color: "#94a3b8", fontSize: 13 }}>Owner: <b style={{ color: "#e2e8f0" }}>{d.owner}</b></span>
                                <span style={{ color: "#38bdf8", fontSize: 13, fontWeight: 700 }}>View Details →</span>
                            </div>
                        </div>
                    ))}
                </div>

                {filtered.length === 0 && <p style={{ textAlign: "center", color: "#94a3b8", marginTop: 40 }}>No devices found.</p>}
            </div>
        </div>
    );
}
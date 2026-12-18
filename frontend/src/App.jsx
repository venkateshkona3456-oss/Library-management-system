import { useState } from "react";
import api from "./services/api";
import "./App.css";

function App() {
  const [status, setStatus] = useState("idle");
  const [message, setMessage] = useState("");

  const testBackendConnection = async () => {
    setStatus("loading");
    setMessage("");

    try {
      const response = await api.get("/api/health");

      if (response.data?.status === "UP") {
        setStatus("success");
        setMessage("Backend Connected");
      } else {
        setStatus("error");
        setMessage("Backend Connection Failed");
      }
    } catch {
      setStatus("error");
      setMessage("Backend Connection Failed");
    }
  };

  return (
    <main className="app-shell">
      <section className="hero-card">
        <div className="eyebrow">Phase 1</div>

        <h1>Student Library Management System</h1>

        <p className="description">
          A modern foundation for managing library services, starting with a
          reliable connection to the backend system.
        </p>

        <button
          className="connection-button"
          type="button"
          onClick={testBackendConnection}
          disabled={status === "loading"}
        >
          {status === "loading"
            ? "Testing Connection..."
            : "Test Backend Connection"}
        </button>

        {message && (
          <div className={`status-message ${status}`} role="status">
            <span className="status-dot" />
            {message}
          </div>
        )}
      </section>
    </main>
  );
}

export default App;
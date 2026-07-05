import { useState, useEffect } from 'react'
import mockData from './mockData.json'
import './App.css'

function App() {
  const [data, setData] = useState(null)

  useEffect(() => {
    // Simulate network delay for fetching Phase 1 local JSON
    setTimeout(() => {
      setData(mockData)
    }, 500)
  }, [])

  if (!data) {
    return <div className="loading">Loading dashboard...</div>
  }

  return (
    <div className="dashboard-container">
      <header className="header">
        <h1>Caregiver Dashboard</h1>
        <p className="subtitle">Monitoring {data.patientName}'s Wellness</p>
      </header>

      <main className="main-content">
        <section className="card highlight-card">
          <h2>Today's Overview</h2>
          <div className="stats-grid">
            <div className="stat-item">
              <span className="stat-label">Wellness Score</span>
              <span className="stat-value highlight">{data.todayStatus.wellnessScore}/100</span>
            </div>
            <div className="stat-item">
              <span className="stat-label">Mood</span>
              <span className="stat-value">{data.todayStatus.mood}</span>
            </div>
            <div className="stat-item">
              <span className="stat-label">Medications</span>
              <span className="stat-value">{data.todayStatus.medicationAdherence}</span>
            </div>
            <div className="stat-item">
              <span className="stat-label">Routines</span>
              <span className="stat-value">{data.todayStatus.routineCompletion}</span>
            </div>
          </div>
        </section>

        <section className="card">
          <h2>Recent Activity</h2>
          <ul className="activity-list">
            {data.recentAlerts.map(alert => (
              <li key={alert.id} className="activity-item">
                <span className="activity-time">{alert.time}</span>
                <span className="activity-message">
                  {alert.type === 'Success' ? '✅ ' : 'ℹ️ '}
                  {alert.message}
                </span>
              </li>
            ))}
          </ul>
        </section>

        <section className="card">
          <h2>7-Day Cognitive Trend</h2>
          <div className="trend-bar-chart">
            {data.cognitiveTrends.map(trend => (
              <div key={trend.day} className="trend-bar-container">
                <div className="trend-bar" style={{ height: `${trend.score}%` }}>
                  <span className="trend-score">{trend.score}</span>
                </div>
                <span className="trend-day">{trend.day}</span>
              </div>
            ))}
          </div>
        </section>
      </main>
    </div>
  )
}

export default App

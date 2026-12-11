import { useEffect, useState } from 'react'
import { api } from '../api'

export default function History() {
  const [rows, setRows] = useState([])
  const [error, setError] = useState(null)

  const load = () => api.getDbHistory(30).then(d => {
    if (d.error) setError(d.error)
    else { setRows(d.history); setError(null) }
  })

  useEffect(() => { load() }, [])

  return (
    <div>
      <div className="d-flex justify-content-between align-items-center mb-3">
        <h5 className="mb-0">Command History</h5>
        <button className="btn btn-sm btn-outline-secondary" onClick={load}>Refresh</button>
      </div>
      <p className="text-muted small">Commands run from the Users tab are saved to the database. This list survives restarts.</p>
      {error && <div className="alert alert-danger py-1 small">{error}</div>}
      {!error && rows.length === 0 && <p className="text-muted">No commands recorded yet.</p>}
      {rows.length > 0 && (
        <table className="table table-sm table-hover">
          <thead className="table-light">
            <tr><th>#</th><th>User</th><th>Action</th><th>Time</th></tr>
          </thead>
          <tbody>
            {rows.map(r => (
              <tr key={r.id}>
                <td className="text-muted">{r.id}</td>
                <td><code>{r.userId}</code></td>
                <td>{r.action}</td>
                <td className="text-muted small">{r.timestamp}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  )
}

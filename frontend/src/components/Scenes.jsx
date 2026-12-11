import { useState } from 'react'
import { api } from '../api'

const SCENES = [
  { key: 'leaveHome',  label: 'Leave Home',  desc: 'Lights off, doors locked' },
  { key: 'arriveHome', label: 'Arrive Home', desc: 'Lights on, doors unlocked' },
  { key: 'nightMode',  label: 'Night Mode',  desc: 'Lights off, doors locked, thermostats idle' },
  { key: 'movieMode',  label: 'Movie Mode',  desc: 'Lights off, thermostats cooling' },
]

export default function Scenes() {
  const [msg, setMsg] = useState(null)

  const trigger = async (key, label) => {
    const before = Object.fromEntries((await api.getDevices()).map(d => [d.id, d.state]))
    await api.triggerScene(key)
    const after = await api.getDevices()
    const changes = after.filter(d => before[d.id] !== d.state).map(d => `${d.name}: ${before[d.id]} → ${d.state}`)
    setMsg(`${label}: ` + (changes.length ? changes.join(', ') : 'nothing to change'))
  }

  return (
    <div>
      <h5 className="mb-3">Scenes</h5>
      <p className="text-muted small">One click runs a whole sequence of device actions through a single facade call.</p>
      {msg && <div className="alert alert-info py-1 small mb-3">{msg}</div>}
      <div className="row g-3">
        {SCENES.map(s => (
          <div className="col-sm-6 col-md-3" key={s.key}>
            <div className="card h-100">
              <div className="card-body d-flex flex-column">
                <h6>{s.label}</h6>
                <p className="text-muted small">{s.desc}</p>
                <button className="btn btn-sm btn-primary mt-auto" onClick={() => trigger(s.key, s.label)}>Run</button>
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  )
}

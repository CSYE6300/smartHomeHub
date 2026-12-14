import { useEffect, useState } from 'react'
import { api } from '../api'

const SCENES = [
  { key: 'leaveHome',  label: 'Leave Home',  desc: 'Lights off, doors locked' },
  { key: 'arriveHome', label: 'Arrive Home', desc: 'Lights on, doors unlocked' },
  { key: 'nightMode',  label: 'Night Mode',  desc: 'Lights off, doors locked, thermostats idle' },
  { key: 'movieMode',  label: 'Movie Mode',  desc: 'Lights off, thermostats cooling' },
]

export default function Scenes() {
  const [users, setUsers] = useState([])
  const [userId, setUserId] = useState('')
  const [msg, setMsg] = useState(null)

  useEffect(() => { api.getUsers().then(setUsers) }, [])

  const changesSince = async (before) => {
    const after = await api.getDevices()
    const changes = after.filter(d => before[d.id] !== d.state).map(d => `${d.name}: ${before[d.id]} → ${d.state}`)
    return changes.length ? changes.join(', ') : 'nothing changed'
  }

  const trigger = async (key, label) => {
    if (!userId) return setMsg({ type: 'warning', text: 'Pick a user first.' })
    const before = Object.fromEntries((await api.getDevices()).map(d => [d.id, d.state]))
    const res = await api.triggerScene(key, userId)
    if (res.error) return setMsg({ type: 'danger', text: res.error })
    setMsg({ type: 'info', text: `${label}: ` + await changesSince(before) })
  }

  const undo = async () => {
    if (!userId) return setMsg({ type: 'warning', text: 'Pick a user first.' })
    const before = Object.fromEntries((await api.getDevices()).map(d => [d.id, d.state]))
    const res = await api.undoCommand({ userId })
    if (res.error) return setMsg({ type: 'danger', text: res.error })
    setMsg({ type: 'info', text: `Undo ${res.undone}: ` + await changesSince(before) })
  }

  return (
    <div>
      <h5 className="mb-3">Scenes</h5>
      <p className="text-muted small">One click runs a whole sequence of device actions through a single facade call. Each scene runs as one command, so one undo reverts the whole scene.</p>
      <div className="d-flex gap-2 mb-3">
        <select className="form-select form-select-sm w-auto" value={userId} onChange={e => setUserId(e.target.value)}>
          <option value="">Run as user...</option>
          {users.map(u => <option key={u.id} value={u.id}>{u.name} ({u.role})</option>)}
        </select>
        <button className="btn btn-sm btn-outline-secondary" onClick={undo}>Undo Last</button>
      </div>
      {msg && <div className={`alert alert-${msg.type} py-1 small mb-3`}>{msg.text}</div>}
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

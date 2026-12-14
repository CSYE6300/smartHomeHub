import { useEffect, useState } from 'react'
import { api } from '../api'

export default function Sensors() {
  const [sensors, setSensors] = useState([])
  const [devices, setDevices] = useState([])
  const [form, setForm] = useState({ id: '', location: '' })
  const [sub, setSub] = useState({ sensorId: '', type: 'LIGHT', deviceId: '' })
  const [msg, setMsg] = useState(null)

  const load = () => {
    api.getSensors().then(setSensors)
    api.getDevices().then(setDevices)
  }

  useEffect(() => { load() }, [])

  const add = async () => {
    if (!form.id || !form.location) return
    const res = await api.addSensor(form)
    setMsg(res.error ? { type: 'danger', text: res.error } : { type: 'success', text: `Sensor ${res.id} added at ${res.location}` })
    setForm({ id: '', location: '' })
    load()
  }

  const subscribe = async () => {
    const automation = sub.type === 'AUTOMATION'
    if (!sub.sensorId || (!automation && !sub.deviceId)) return
    const res = await api.subscribeSensor(sub.sensorId, { type: sub.type, deviceId: sub.deviceId })
    if (res.error) setMsg({ type: 'danger', text: res.error })
    else if (automation) setMsg({ type: 'success', text: `Automation engine now watches ${res.sensorId}. Motion runs the active rule.` })
    else setMsg({ type: 'success', text: `${res.observer} observer on ${res.deviceName} now watches ${res.sensorId}` })
  }

  const trigger = async (id) => {
    const before = Object.fromEntries(devices.map(d => [d.id, d.state]))
    await api.triggerSensor(id)
    const after = await api.getDevices()
    setDevices(after)
    const changes = after.filter(d => before[d.id] !== d.state).map(d => `${d.name}: ${before[d.id]} → ${d.state}`)
    setMsg({ type: 'info', text: `Motion at ${id}. ` + (changes.length ? changes.join(', ') : 'No device changed state.') })
  }

  const watchable = devices.filter(d => d.type === (sub.type === 'LIGHT' ? 'LIGHT' : 'LOCK'))

  return (
    <div>
      <h5 className="mb-3">Motion Sensors</h5>

      <div className="row g-2 mb-3 align-items-end">
        <div className="col-auto">
          <input className="form-control form-control-sm" placeholder="Sensor ID" value={form.id} onChange={e => setForm({ ...form, id: e.target.value })} />
        </div>
        <div className="col-auto">
          <input className="form-control form-control-sm" placeholder="Location" value={form.location} onChange={e => setForm({ ...form, location: e.target.value })} />
        </div>
        <div className="col-auto">
          <button className="btn btn-sm btn-primary" onClick={add}>Add Sensor</button>
        </div>
      </div>

      <h6 className="mb-2">Subscribe Device</h6>
      <div className="row g-2 mb-3 align-items-end">
        <div className="col-auto">
          <select className="form-select form-select-sm" value={sub.sensorId} onChange={e => setSub({ ...sub, sensorId: e.target.value })}>
            <option value="">Sensor...</option>
            {sensors.map(s => <option key={s.id} value={s.id}>{s.id} ({s.location})</option>)}
          </select>
        </div>
        <div className="col-auto">
          <select className="form-select form-select-sm" value={sub.type} onChange={e => setSub({ ...sub, type: e.target.value, deviceId: '' })}>
            <option value="LIGHT">LIGHT (turn on light)</option>
            <option value="SECURITY">SECURITY (trigger lock alarm)</option>
            <option value="AUTOMATION">AUTOMATION (run active rule)</option>
          </select>
        </div>
        {sub.type !== 'AUTOMATION' && (
          <div className="col-auto">
            <select className="form-select form-select-sm" value={sub.deviceId} onChange={e => setSub({ ...sub, deviceId: e.target.value })}>
              <option value="">Device...</option>
              {watchable.map(d => <option key={d.id} value={d.id}>{d.name}</option>)}
            </select>
          </div>
        )}
        <div className="col-auto">
          <button className="btn btn-sm btn-secondary" onClick={subscribe}>Subscribe</button>
        </div>
      </div>

      {msg && <div className={`alert alert-${msg.type} py-1 small mb-3`}>{msg.text}</div>}

      {sensors.length === 0 && <p className="text-muted">No sensors yet.</p>}
      <div className="row g-3">
        {sensors.map(s => (
          <div className="col-sm-6 col-md-4" key={s.id}>
            <div className="card h-100">
              <div className="card-body">
                <h6 className="card-title">{s.location}</h6>
                <p className="text-muted small"><code>{s.id}</code></p>
                <button className="btn btn-sm btn-warning" onClick={() => trigger(s.id)}>Simulate Motion</button>
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  )
}

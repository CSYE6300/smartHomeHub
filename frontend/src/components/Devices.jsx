import { useEffect, useState } from 'react'
import { api } from '../api'

const ACTIONS = {
  LIGHT:      ['turnOn', 'turnOff'],
  LOCK:       ['lock', 'unlock', 'triggerAlarm', 'clearAlarm'],
  THERMOSTAT: ['heat', 'cool', 'idle'],
}

const STATE_COLOR = {
  ON: 'success', OFF: 'secondary', LOCKED: 'danger', UNLOCKED: 'warning',
  ALARM: 'danger', HEATING: 'warning', COOLING: 'info', IDLE: 'secondary',
}

export default function Devices() {
  const [devices, setDevices] = useState([])
  const [form, setForm] = useState({ type: 'LIGHT', id: '', name: '' })
  const [msg, setMsg] = useState(null)

  const load = () => api.getDevices().then(setDevices)

  // Poll every 2 seconds so changes made by sensors, scenes or other tabs show up live.
  useEffect(() => {
    load()
    const timer = setInterval(load, 2000)
    return () => clearInterval(timer)
  }, [])

  const add = async () => {
    if (!form.id || !form.name) return
    const res = await api.addDevice(form)
    setMsg(res.error ? { type: 'danger', text: res.error } : { type: 'success', text: `Factory created ${res.type} "${res.name}"` })
    setForm({ ...form, id: '', name: '' })
    load()
  }

  const act = async (id, action) => {
    const res = await api.deviceAction(id, action)
    const changed = res.stateBefore !== res.stateAfter
    setMsg({
      type: changed ? 'success' : 'warning',
      text: changed
        ? `${res.name}: ${res.stateBefore} → ${res.stateAfter}`
        : `${res.name}: '${action}' not allowed in state ${res.stateBefore}`,
    })
    load()
  }

  return (
    <div>
      <h5 className="mb-3">Devices <span className="badge bg-success-subtle text-success-emphasis small fw-normal">live</span></h5>

      <div className="row g-2 mb-3 align-items-end">
        <div className="col-auto">
          <select className="form-select form-select-sm" value={form.type} onChange={e => setForm({ ...form, type: e.target.value })}>
            <option>LIGHT</option>
            <option>LOCK</option>
            <option>THERMOSTAT</option>
          </select>
        </div>
        <div className="col-auto">
          <input className="form-control form-control-sm" placeholder="Device ID" value={form.id} onChange={e => setForm({ ...form, id: e.target.value })} />
        </div>
        <div className="col-auto">
          <input className="form-control form-control-sm" placeholder="Device Name" value={form.name} onChange={e => setForm({ ...form, name: e.target.value })} />
        </div>
        <div className="col-auto">
          <button className="btn btn-sm btn-primary" onClick={add}>Add Device</button>
        </div>
      </div>

      {msg && <div className={`alert alert-${msg.type} py-1 small mb-3`}>{msg.text}</div>}

      {devices.length === 0 && <p className="text-muted">No devices registered.</p>}
      <div className="row g-3">
        {devices.map(d => (
          <div className="col-sm-6 col-lg-4" key={d.id}>
            <div className="card h-100">
              <div className="card-body">
                <div className="d-flex justify-content-between align-items-start">
                  <h6 className="card-title mb-1">{d.name}</h6>
                  <span className={`badge bg-${STATE_COLOR[d.state] ?? 'secondary'}`}>{d.state}</span>
                </div>
                <p className="text-muted small mb-3">{d.type} &middot; <code>{d.id}</code></p>
                <div className="d-flex flex-wrap gap-1">
                  {(ACTIONS[d.type] ?? []).map(a => (
                    <button key={a} className="btn btn-sm btn-outline-dark" onClick={() => act(d.id, a)}>{a}</button>
                  ))}
                </div>
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  )
}

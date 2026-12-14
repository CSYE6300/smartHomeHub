import { useEffect, useState } from 'react'
import { api } from '../api'

export default function Decorators() {
  const [devices, setDevices] = useState([])
  const [energy, setEnergy] = useState({})
  const [brightness, setBrightness] = useState({})
  const [voice, setVoice] = useState({})
  const [phrase, setPhrase] = useState({})
  const [msg, setMsg] = useState(null)

  const refresh = async () => {
    const list = await api.getDevices()
    setDevices(list)
    const e = {}, b = {}, v = {}
    await Promise.all(list.map(async d => {
      const er = await fetch(`/api/decorators/energy/${d.id}`)
      if (er.ok) e[d.id] = await er.json()
      const vr = await fetch(`/api/decorators/voice/${d.id}`)
      if (vr.ok) v[d.id] = true
      if (d.type === 'LIGHT') {
        const br = await fetch(`/api/decorators/brightness/${d.id}`)
        if (br.ok) b[d.id] = await br.json()
      }
    }))
    setEnergy(e)
    setBrightness(b)
    setVoice(v)
  }

  const speak = async (d) => {
    const text = phrase[d.id]
    if (!text) return
    const res = await api.voiceCommand(d.id, text)
    setMsg(res.error
      ? { type: 'danger', text: res.error }
      : { type: res.stateBefore === res.stateAfter ? 'warning' : 'success', text: `"${text}" → ${res.action}: ${res.stateBefore} → ${res.stateAfter}` })
    setPhrase({ ...phrase, [d.id]: '' })
    refresh()
  }

  useEffect(() => { refresh() }, [])

  const run = async (promise, okText) => {
    const res = await promise
    setMsg(res.error ? { type: 'danger', text: res.error } : { type: 'success', text: okText })
    refresh()
  }

  return (
    <div>
      <div className="d-flex justify-content-between align-items-center mb-3">
        <h5 className="mb-0">Device Decorators</h5>
        <button className="btn btn-sm btn-outline-secondary" onClick={refresh}>Refresh</button>
      </div>
      <p className="text-muted small">Wrap a device to add behavior at runtime. The decorated device replaces the original in the hub, so every later state change (from any tab) goes through the wrapper.</p>

      {msg && <div className={`alert alert-${msg.type} py-1 small mb-3`}>{msg.text}</div>}

      <div className="table-responsive">
        <table className="table table-sm align-middle">
          <thead className="table-light">
            <tr><th>Device</th><th>State</th><th>Energy Monitor</th><th>Brightness</th><th>Voice Control</th></tr>
          </thead>
          <tbody>
            {devices.map(d => {
              const e = energy[d.id]
              const b = brightness[d.id]
              return (
                <tr key={d.id}>
                  <td>{d.name} <span className="text-muted small">({d.type})</span></td>
                  <td><span className="badge bg-secondary">{d.state}</span></td>
                  <td>
                    {e ? (
                      <div className="d-flex gap-2 align-items-center">
                        <span className="small">{e.totalEnergyKwh} kWh</span>
                        <button className="btn btn-sm btn-outline-secondary" onClick={() => run(api.resetEnergy(d.id), `Energy reset for ${d.name}`)}>Reset</button>
                      </div>
                    ) : (
                      <button className="btn btn-sm btn-outline-primary" onClick={() => run(api.wrapEnergy(d.id), `${d.name} wrapped with EnergyMonitor`)}>Wrap</button>
                    )}
                  </td>
                  <td>
                    {d.type !== 'LIGHT' ? <span className="text-muted small">lights only</span> : b ? (
                      <div className="d-flex gap-2 align-items-center">
                        <input
                          key={b.brightness}
                          type="range" min="0" max="100" step="10"
                          defaultValue={b.brightness}
                          onMouseUp={ev => run(api.setBrightness(d.id, Number(ev.target.value)), `${d.name} brightness set to ${ev.target.value}%`)}
                          onTouchEnd={ev => run(api.setBrightness(d.id, Number(ev.target.value)), `${d.name} brightness set to ${ev.target.value}%`)}
                        />
                        <span className="small">{b.brightness}%</span>
                      </div>
                    ) : (
                      <button className="btn btn-sm btn-outline-primary" onClick={() => run(api.wrapBrightness(d.id), `${d.name} wrapped with Brightness`)}>Wrap</button>
                    )}
                  </td>
                  <td>
                    {voice[d.id] ? (
                      <div className="d-flex gap-2">
                        <input
                          className="form-control form-control-sm"
                          placeholder={d.type === 'LOCK' ? 'lock the door' : d.type === 'THERMOSTAT' ? 'heat the room' : 'turn on the light'}
                          value={phrase[d.id] ?? ''}
                          onChange={ev => setPhrase({ ...phrase, [d.id]: ev.target.value })}
                          onKeyDown={ev => ev.key === 'Enter' && speak(d)}
                        />
                        <button className="btn btn-sm btn-outline-dark" onClick={() => speak(d)}>Say</button>
                      </div>
                    ) : (
                      <button className="btn btn-sm btn-outline-primary" onClick={() => run(api.wrapVoice(d.id), `${d.name} wrapped with VoiceControl`)}>Wrap</button>
                    )}
                  </td>
                </tr>
              )
            })}
            {devices.length === 0 && <tr><td colSpan="5" className="text-muted">No devices. Add some in the Devices tab.</td></tr>}
          </tbody>
        </table>
      </div>
    </div>
  )
}

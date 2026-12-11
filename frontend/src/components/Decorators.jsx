import { useEffect, useState } from 'react'
import { api } from '../api'

export default function Decorators() {
  const [devices, setDevices] = useState([])
  const [energy, setEnergy] = useState({})
  const [brightness, setBrightness] = useState({})
  const [msg, setMsg] = useState(null)

  const refresh = async () => {
    const list = await api.getDevices()
    setDevices(list)
    const e = {}, b = {}
    await Promise.all(list.map(async d => {
      const er = await fetch(`/api/decorators/energy/${d.id}`)
      if (er.ok) e[d.id] = await er.json()
      if (d.type === 'LIGHT') {
        const br = await fetch(`/api/decorators/brightness/${d.id}`)
        if (br.ok) b[d.id] = await br.json()
      }
    }))
    setEnergy(e)
    setBrightness(b)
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
            <tr><th>Device</th><th>State</th><th>Energy Monitor</th><th>Brightness</th></tr>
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
                </tr>
              )
            })}
            {devices.length === 0 && <tr><td colSpan="4" className="text-muted">No devices. Add some in the Devices tab.</td></tr>}
          </tbody>
        </table>
      </div>
    </div>
  )
}

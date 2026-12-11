import { useEffect, useState } from 'react'
import { api } from '../api'

export default function Automation() {
  const [rules, setRules] = useState([])
  const [active, setActive] = useState(null)
  const [msg, setMsg] = useState(null)

  useEffect(() => {
    api.getRules().then(setRules)
    api.getActiveRule().then(a => setActive(a.activeRule !== 'none' ? a.activeRule : null))
  }, [])

  const activate = async (name) => {
    await api.activateRule(name)
    setActive(name)
    setMsg(`Active rule switched to ${name}`)
  }

  const run = async () => {
    const before = Object.fromEntries((await api.getDevices()).map(d => [d.id, d.state]))
    await api.runRule()
    const after = await api.getDevices()
    const changes = after.filter(d => before[d.id] !== d.state).map(d => `${d.name}: ${before[d.id]} → ${d.state}`)
    setMsg(`Ran ${active}: ` + (changes.length ? changes.join(', ') : 'nothing to change'))
  }

  return (
    <div>
      <h5 className="mb-3">Automation Rules</h5>
      <p className="text-muted small">Pick a rule, then run it. The engine swaps behavior without changing its own code.</p>
      {msg && <div className="alert alert-info py-1 small mb-3">{msg}</div>}
      <div className="list-group mb-3">
        {rules.map(r => (
          <button
            key={r.name}
            className={`list-group-item list-group-item-action d-flex justify-content-between align-items-center ${active === r.name ? 'active' : ''}`}
            onClick={() => activate(r.name)}
          >
            <span><strong>{r.name}</strong> <span className="ms-2 small">{r.description}</span></span>
            {active === r.name && <span className="badge bg-light text-dark">Active</span>}
          </button>
        ))}
      </div>
      <button className="btn btn-warning" onClick={run} disabled={!active}>
        Run Active Rule
      </button>
    </div>
  )
}

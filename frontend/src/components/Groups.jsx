import { useEffect, useState } from 'react'
import { api } from '../api'

export default function Groups() {
  const [groups, setGroups] = useState([])
  const [devices, setDevices] = useState([])
  const [form, setForm] = useState({ id: '', name: '' })
  const [pick, setPick] = useState({})
  const [msg, setMsg] = useState(null)

  const load = () => {
    api.getGroups().then(setGroups)
    api.getDevices().then(setDevices)
  }

  useEffect(() => { load() }, [])

  const create = async () => {
    if (!form.id || !form.name) return
    const res = await api.createGroup(form)
    setMsg(res.error ? { type: 'danger', text: res.error } : { type: 'success', text: `Group "${res.name}" created` })
    setForm({ id: '', name: '' })
    load()
  }

  const addChild = async (gid) => {
    if (!pick[gid]) return
    const [kind, id] = pick[gid].split(':')
    const res = await api.addToGroup(gid, kind === 'g' ? { groupId: id } : { deviceId: id })
    setMsg(res.error ? { type: 'danger', text: res.error } : { type: 'success', text: `${res.added} added to ${res.groupName}` })
    load()
  }

  const groupAction = async (gid, action) => {
    const before = Object.fromEntries(devices.map(d => [d.id, d.state]))
    const res = await api.groupAction(gid, action)
    const after = await api.getDevices()
    setDevices(after)
    const changes = after.filter(d => before[d.id] !== d.state).map(d => `${d.name}: ${before[d.id]} → ${d.state}`)
    setMsg({ type: 'info', text: `${res.group} ${action}. ` + (changes.length ? changes.join(', ') : 'No device changed state.') })
  }

  return (
    <div>
      <h5 className="mb-3">Groups</h5>
      <div className="row g-2 mb-3 align-items-end">
        <div className="col-auto">
          <input className="form-control form-control-sm" placeholder="Group ID" value={form.id} onChange={e => setForm({ ...form, id: e.target.value })} />
        </div>
        <div className="col-auto">
          <input className="form-control form-control-sm" placeholder="Group Name" value={form.name} onChange={e => setForm({ ...form, name: e.target.value })} />
        </div>
        <div className="col-auto">
          <button className="btn btn-sm btn-primary" onClick={create}>Create Group</button>
        </div>
      </div>

      {msg && <div className={`alert alert-${msg.type} py-1 small mb-3`}>{msg.text}</div>}

      {groups.length === 0 && <p className="text-muted">No groups yet.</p>}
      <div className="row g-3">
        {groups.map(g => (
          <div className="col-md-6 col-lg-4" key={g.id}>
            <div className="card h-100">
              <div className="card-body">
                <h6 className="card-title">{g.name} <span className="text-muted small"><code>{g.id}</code></span></h6>
                <ul className="small mb-2">
                  {g.devices.map(d => <li key={d.id}>{d.name}{d.type === 'GROUP' && <span className="badge bg-info-subtle text-info-emphasis ms-1">group</span>}</li>)}
                  {g.devices.length === 0 && <li className="text-muted">empty</li>}
                </ul>
                <div className="d-flex gap-2 mb-2">
                  <select className="form-select form-select-sm" value={pick[g.id] ?? ''} onChange={e => setPick({ ...pick, [g.id]: e.target.value })}>
                    <option value="">Add device or group...</option>
                    <optgroup label="Devices">
                      {devices.map(d => <option key={d.id} value={`d:${d.id}`}>{d.name}</option>)}
                    </optgroup>
                    <optgroup label="Groups">
                      {groups.filter(o => o.id !== g.id).map(o => <option key={o.id} value={`g:${o.id}`}>{o.name}</option>)}
                    </optgroup>
                  </select>
                  <button className="btn btn-sm btn-outline-primary" onClick={() => addChild(g.id)}>Add</button>
                </div>
                <div className="d-flex flex-wrap gap-2">
                  <button className="btn btn-sm btn-outline-success" onClick={() => groupAction(g.id, 'turnOn')}>All On</button>
                  <button className="btn btn-sm btn-outline-danger" onClick={() => groupAction(g.id, 'turnOff')}>All Off</button>
                  <button className="btn btn-sm btn-outline-dark" onClick={() => groupAction(g.id, 'lock')}>Lock All</button>
                  <button className="btn btn-sm btn-outline-warning" onClick={() => groupAction(g.id, 'unlock')}>Unlock All</button>
                </div>
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  )
}

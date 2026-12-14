import { useEffect, useState } from 'react'
import { api } from '../api'

const COMMANDS = ['turnOn', 'turnOff', 'lock', 'unlock']

export default function Users() {
  const [users, setUsers] = useState([])
  const [devices, setDevices] = useState([])
  const [form, setForm] = useState({ name: '', role: 'ADMIN' })
  const [cmd, setCmd] = useState({ userId: '', deviceId: '', action: 'turnOn' })
  const [msg, setMsg] = useState(null)

  const load = () => {
    api.getUsers().then(setUsers)
    api.getDevices().then(setDevices)
  }

  useEffect(() => { load() }, [])

  const add = async () => {
    if (!form.name) return
    const res = await api.addUser(form)
    setMsg(res.error ? { type: 'danger', text: res.error } : { type: 'success', text: `Factory created ${res.role} "${res.name}" (${res.id})` })
    setForm({ ...form, name: '' })
    load()
  }

  const execute = async () => {
    if (!cmd.userId || !cmd.deviceId) return
    const res = await api.executeCommand(cmd)
    if (res.error) setMsg({ type: 'danger', text: res.error })
    else if (res.stateBefore === res.stateAfter) setMsg({ type: 'warning', text: `${res.user}: ${res.command} had no effect (state ${res.stateAfter}). Guests are denied; invalid transitions are ignored.` })
    else setMsg({ type: 'success', text: `${res.user}: ${res.command}  ${res.stateBefore} → ${res.stateAfter}` })
    load()
  }

  const undo = async () => {
    if (!cmd.userId) return
    const res = await api.undoCommand({ userId: cmd.userId })
    setMsg(res.error ? { type: 'danger', text: res.error } : { type: 'info', text: `${res.user} undo: ${res.undone}` })
    load()
  }

  const redo = async () => {
    if (!cmd.userId) return
    const res = await api.redoCommand({ userId: cmd.userId })
    setMsg(res.error ? { type: 'danger', text: res.error } : { type: 'info', text: `${res.user} redo: ${res.redone}` })
    load()
  }

  return (
    <div>
      <h5 className="mb-3">Users</h5>
      <div className="row g-2 mb-3 align-items-end">
        <div className="col-auto">
          <input className="form-control form-control-sm" placeholder="Name" value={form.name} onChange={e => setForm({ ...form, name: e.target.value })} />
        </div>
        <div className="col-auto">
          <select className="form-select form-select-sm" value={form.role} onChange={e => setForm({ ...form, role: e.target.value })}>
            <option>ADMIN</option>
            <option>GUEST</option>
          </select>
        </div>
        <div className="col-auto">
          <button className="btn btn-sm btn-primary" onClick={add}>Add User</button>
        </div>
      </div>

      <table className="table table-sm mb-4">
        <thead className="table-light"><tr><th>ID</th><th>Name</th><th>Role</th></tr></thead>
        <tbody>
          {users.map(u => (
            <tr key={u.id}><td><code>{u.id}</code></td><td>{u.name}</td><td>{u.role}</td></tr>
          ))}
          {users.length === 0 && <tr><td colSpan="3" className="text-muted">No users yet.</td></tr>}
        </tbody>
      </table>

      <h6 className="mb-2">Run Command</h6>
      <div className="row g-2 mb-3 align-items-end">
        <div className="col-auto">
          <select className="form-select form-select-sm" value={cmd.userId} onChange={e => setCmd({ ...cmd, userId: e.target.value })}>
            <option value="">User...</option>
            {users.map(u => <option key={u.id} value={u.id}>{u.name} ({u.role})</option>)}
          </select>
        </div>
        <div className="col-auto">
          <select className="form-select form-select-sm" value={cmd.deviceId} onChange={e => setCmd({ ...cmd, deviceId: e.target.value })}>
            <option value="">Device...</option>
            {devices.map(d => <option key={d.id} value={d.id}>{d.name} [{d.state}]</option>)}
          </select>
        </div>
        <div className="col-auto">
          <select className="form-select form-select-sm" value={cmd.action} onChange={e => setCmd({ ...cmd, action: e.target.value })}>
            {COMMANDS.map(c => <option key={c}>{c}</option>)}
          </select>
        </div>
        <div className="col-auto d-flex gap-2">
          <button className="btn btn-sm btn-success" onClick={execute}>Execute</button>
          <button className="btn btn-sm btn-outline-secondary" onClick={undo}>Undo Last</button>
          <button className="btn btn-sm btn-outline-secondary" onClick={redo}>Redo</button>
        </div>
      </div>

      {msg && <div className={`alert alert-${msg.type} py-1 small`}>{msg.text}</div>}
    </div>
  )
}

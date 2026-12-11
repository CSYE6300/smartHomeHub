import { useState } from 'react'
import Devices from './components/Devices'
import Groups from './components/Groups'
import Scenes from './components/Scenes'
import History from './components/History'
import Users from './components/Users'
import Decorators from './components/Decorators'
import Sensors from './components/Sensors'
import Automation from './components/Automation'

const TABS = [
  { key: 'devices', label: 'Devices', el: <Devices /> },
  { key: 'groups',  label: 'Groups',  el: <Groups /> },
  { key: 'scenes',  label: 'Scenes',  el: <Scenes /> },
  { key: 'history', label: 'History', el: <History /> },
  { key: 'users',      label: 'Users',      el: <Users /> },
  { key: 'decorators', label: 'Decorators', el: <Decorators /> },
  { key: 'sensors',    label: 'Sensors',    el: <Sensors /> },
  { key: 'automation', label: 'Automation', el: <Automation /> },
]

export default function App() {
  const [tab, setTab] = useState(TABS[0]?.key)

  return (
    <div className="min-vh-100 bg-light">
      <nav className="navbar navbar-dark bg-dark px-4">
        <span className="navbar-brand fw-bold">SmartHomeHub</span>
        <span className="text-secondary small">Group 9 &middot; CSYE6300</span>
      </nav>

      <div className="container-fluid py-4">
        <ul className="nav nav-tabs mb-4">
          {TABS.map(t => (
            <li className="nav-item" key={t.key}>
              <button className={`nav-link ${tab === t.key ? 'active' : ''}`} onClick={() => setTab(t.key)}>
                {t.label}
              </button>
            </li>
          ))}
        </ul>

        <div className="bg-white rounded shadow-sm p-4">
          {TABS.find(t => t.key === tab)?.el ?? <p className="text-muted mb-0">No tabs yet.</p>}
        </div>
      </div>
    </div>
  )
}

const base = '/api'

const json = r => r.json()
const post = (url, body) => fetch(url, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) }).then(json)
const put  = (url, body) => fetch(url, { method: 'PUT',  headers: { 'Content-Type': 'application/json' }, body: body ? JSON.stringify(body) : undefined }).then(json)
const del  = url => fetch(url, { method: 'DELETE' }).then(json)
const get  = url => fetch(url).then(json)

export const api = {
  // Devices (Factory + State)
  getDevices:    ()           => get(`${base}/devices`),
  addDevice:     (body)       => post(`${base}/devices`, body),
  deviceAction:  (id, action) => put(`${base}/devices/${id}/${action}`),

  // Users (Factory)
  getUsers:  ()     => get(`${base}/users`),
  addUser:   (body) => post(`${base}/users`, body),

  // Commands (Command pattern)
  executeCommand: (body) => post(`${base}/commands/execute`, body),
  undoCommand:    (body) => post(`${base}/commands/undo`, body),
  redoCommand:    (body) => post(`${base}/commands/redo`, body),

  // Sensors (Observer)
  getSensors:      ()           => get(`${base}/sensors`),
  addSensor:       (body)       => post(`${base}/sensors`, body),
  subscribeSensor: (id, body)   => post(`${base}/sensors/${id}/subscribe`, body),
  triggerSensor:   (id)         => post(`${base}/sensors/${id}/trigger`, {}),

  // Groups (Composite)
  getGroups:    ()        => get(`${base}/groups`),
  createGroup:  (body)    => post(`${base}/groups`, body),
  addToGroup:   (gid, body)     => post(`${base}/groups/${gid}/add`, body),
  groupAction:  (id, action)    => put(`${base}/groups/${id}/${action}`),

  // Scenes (Facade)
  getScenes:    ()      => get(`${base}/scenes`),
  triggerScene: (scene, userId) => post(`${base}/scenes/${scene}`, { userId }),

  // Automation (Strategy)
  getRules:     () => get(`${base}/automation/rules`),
  getActiveRule:() => get(`${base}/automation/active`),
  activateRule: (name) => post(`${base}/automation/rules/${name}/activate`, {}),
  runRule:      ()     => post(`${base}/automation/run`, {}),

  // Decorators
  wrapEnergy:      (deviceId)       => post(`${base}/decorators/energy/${deviceId}`, {}),
  getEnergy:       (deviceId)       => get(`${base}/decorators/energy/${deviceId}`),
  resetEnergy:     (deviceId)       => del(`${base}/decorators/energy/${deviceId}`),
  wrapBrightness:  (deviceId)       => post(`${base}/decorators/brightness/${deviceId}`, {}),
  getBrightness:   (deviceId)       => get(`${base}/decorators/brightness/${deviceId}`),
  setBrightness:   (deviceId, level)=> put(`${base}/decorators/brightness/${deviceId}`, { level }),
  wrapVoice:       (deviceId)       => post(`${base}/decorators/voice/${deviceId}`, {}),
  voiceCommand:    (deviceId, phrase) => post(`${base}/decorators/voice/${deviceId}/command`, { phrase }),

  // History (Command persistence to DB)
  getDbHistory: (limit = 30) => get(`${base}/commands/db-history?limit=${limit}`),
}

import { useState } from 'react'
import { Page } from './GovernanceControls'
import { today, useGovernance } from './governanceApi'

function ZoneSelect({ zones, label }) {
    return <label>{label}<select required name="zoneId" defaultValue="">
        <option value="">Choose a zone</option>{zones.map(z => <option key={z.zoneId} value={z.zoneId}>{z.zoneName}</option>)}
    </select></label>
}

export default function AdminAccounts() {
    const state = useGovernance('/zones', '/admins/zone-admins')
    const [role, setRole] = useState('')
    const [zones, admins] = state.data
    async function create(event) {
        event.preventDefault()
        const form = event.currentTarget
        const fields = Object.fromEntries(new FormData(form))
        const data = { ...fields, dob: fields.dob || null, zoneId: fields.zoneId ? Number(fields.zoneId) : null }
        if (await state.save('/admins', data, 'Account created for ' + fields.username + '.')) {
            form.reset()
            setRole('')
        }
    }
    async function assign(event) {
        event.preventDefault()
        const fields = new FormData(event.currentTarget)
        const admin = admins.find(a => a.adminId === Number(fields.get('adminId')))
        const zone = zones.find(z => z.zoneId === Number(fields.get('zoneId')))
        await state.save('/admins/' + admin.adminId + '/zone', { zoneId: zone.zoneId }, admin.adminName + ' is assigned to ' + zone.zoneName + '.', 'PUT')
    }
    return <Page title="Admin accounts" state={state}>{zones && <>
        <form onSubmit={create}><h2>Create an admin</h2><div className="gov-fields">
            <label>First name<input name="firstName" maxLength={30} required /></label>
            <label>Middle name (optional)<input name="middleName" maxLength={30} /></label>
            <label>Last name<input name="lastName" maxLength={30} required /></label>
            <label>Username<input name="username" maxLength={30} autoComplete="off" required /></label>
            <label>Password<input name="password" type="password" autoComplete="new-password" maxLength={30} required /></label>
            <label>Email<input name="email" type="email" maxLength={100} required /></label>
            <label>Phone (optional, 11 digits)<input name="phone" type="tel" pattern="[0-9]{11}" maxLength={11} /></label>
            <label>Date of birth (optional)<input name="dob" type="date" max={today()} /></label>
            <label>Role<select name="role" value={role} onChange={e => setRole(e.target.value)} required>
                <option value="">Choose a role</option><option>Super Admin</option><option>Zone Admin</option>
            </select></label>
            {role === 'Zone Admin' && <ZoneSelect label="Assigned zone" zones={zones} />}
        </div><button disabled={state.saving}>Create admin</button></form>
        <form onSubmit={assign}><h2>Assign or move a Zone Admin</h2>{admins.length && zones.length ? <>
            <div className="gov-fields"><label>Zone Admin<select name="adminId" required defaultValue=""><option value="">Choose an admin</option>
                {admins.map(a => <option key={a.adminId} value={a.adminId}>{a.adminName} ({a.username}) · {a.zoneName || 'Unassigned'}</option>)}
            </select></label><ZoneSelect label="Destination zone" zones={zones} /></div>
            <button disabled={state.saving}>Save assignment</button>
        </> : <p>A Zone Admin and a delivery zone are needed for assignment.</p>}</form>
    </>}</Page>
}

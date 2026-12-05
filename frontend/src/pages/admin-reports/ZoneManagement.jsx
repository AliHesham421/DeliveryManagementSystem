import { useEffect, useState } from 'react'
import {
    getZones,
    createZone,
    updateZoneFee
} from './adminReportsApi'

export default function ZoneManagement({ canManageZones }) {

    const [zones, setZones] = useState([])
    const [zoneName, setZoneName] = useState('')
    const [deliveryFee, setDeliveryFee] = useState('')

    const [editingId, setEditingId] = useState(null)
    const [newFee, setNewFee] = useState('')

    const [loading, setLoading] = useState(true)
    const [saving, setSaving] = useState(false)
    const [error, setError] = useState('')
    const [success, setSuccess] = useState('')

    async function loadZones() {
        const data = await getZones()
        setZones(data)
    }

    useEffect(() => {

        let active = true

        getZones()
            .then(data => {
                if (active) setZones(data)
            })
            .catch(err => {
                if (active) setError(err.message)
            })
            .finally(() => {
                if (active) setLoading(false)
            })

        return () => {
            active = false
        }

    }, [])

    async function addZone(event) {

        event.preventDefault()

        setError('')
        setSuccess('')
        setSaving(true)

        try {

            await createZone(
                zoneName.trim(),
                Number(deliveryFee)
            )

            setZoneName('')
            setDeliveryFee('')
            setSuccess('Zone created successfully.')

            await loadZones()

        } catch (err) {

            setError(err.message)

        } finally {

            setSaving(false)
        }
    }

    function startEditing(zone) {

        setEditingId(zone.zoneId)
        setNewFee(String(zone.deliveryFee))
        setError('')
        setSuccess('')
    }

    async function saveFee(zoneId) {

        setError('')
        setSuccess('')

        if (newFee.trim() === '' || Number(newFee) < 0) {
            setError('Enter a valid delivery fee.')
            return
        }

        setSaving(true)

        try {

            await updateZoneFee(
                zoneId,
                Number(newFee)
            )

            setEditingId(null)
            setNewFee('')
            setSuccess('Delivery fee updated successfully.')

            await loadZones()

        } catch (err) {

            setError(err.message)

        } finally {

            setSaving(false)
        }
    }

    return (

        <div className="admin-dashboard">

            <div className="admin-heading">
                <div>
                    <h1>Zone Management</h1>
                    <p>Manage delivery zones and their fees.</p>
                </div>
            </div>

            {error && (
                <div className="admin-error">{error}</div>
            )}

            {success && (
                <div className="admin-success">{success}</div>
            )}

            {loading ? (

                <p>Loading zones...</p>

            ) : (

                <>

                    {canManageZones && <div className="admin-table-container">

                        <h2>Create Delivery Zone</h2>

                        <form
                            className="admin-form"
                            onSubmit={addZone}
                        >

                            <label>
                                Zone Name

                                <input
                                    type="text"
                                    value={zoneName}
                                    onChange={e =>
                                        setZoneName(e.target.value)
                                    }
                                    placeholder="Enter zone name"
                                    required
                                />
                            </label>

                            <label>
                                Delivery Fee (EGP)

                                <input
                                    type="number"
                                    min="0"
                                    step="0.01"
                                    value={deliveryFee}
                                    onChange={e =>
                                        setDeliveryFee(e.target.value)
                                    }
                                    placeholder="Enter delivery fee"
                                    required
                                />
                            </label>

                            <button
                                className="admin-button"
                                type="submit"
                                disabled={saving}
                            >
                                Create Zone
                            </button>

                        </form>

                    </div>}

                    <div className="admin-table-container">

                        <h2>Delivery Zones ({zones.length})</h2>

                        <table className="admin-table">

                            <thead>
                            <tr>
                                <th>Zone ID</th>
                                <th>Zone Name</th>
                                <th>Delivery Fee</th>
                                {canManageZones && <th>Actions</th>}
                            </tr>
                            </thead>

                            <tbody>

                            {zones.map(zone => (

                                <tr key={zone.zoneId}>

                                    <td>{zone.zoneId}</td>

                                    <td>{zone.zoneName}</td>

                                    <td>

                                        {editingId === zone.zoneId ? (

                                            <input
                                                className="admin-input"
                                                type="number"
                                                min="0"
                                                step="0.01"
                                                value={newFee}
                                                onChange={e =>
                                                    setNewFee(e.target.value)
                                                }
                                            />

                                        ) : (

                                            Number(zone.deliveryFee)
                                                .toFixed(2) + ' EGP'

                                        )}

                                    </td>

                                    {canManageZones && <td>

                                        {editingId === zone.zoneId ? (

                                            <div className="admin-actions">

                                                <button
                                                    className="admin-button"
                                                    onClick={() =>
                                                        saveFee(zone.zoneId)
                                                    }
                                                    disabled={saving}
                                                >
                                                    Save
                                                </button>

                                                <button
                                                    className="admin-secondary-button"
                                                    onClick={() =>
                                                        setEditingId(null)
                                                    }
                                                    disabled={saving}
                                                >
                                                    Cancel
                                                </button>

                                            </div>

                                        ) : (

                                            <button
                                                className="admin-secondary-button"
                                                onClick={() =>
                                                    startEditing(zone)
                                                }
                                                disabled={saving}
                                            >
                                                Edit Fee
                                            </button>

                                        )}

                                    </td>}

                                </tr>

                            ))}

                            </tbody>

                        </table>

                        {zones.length === 0 && !error && (
                            <p>No delivery zones found.</p>
                        )}

                    </div>

                </>

            )}

        </div>
    )
}
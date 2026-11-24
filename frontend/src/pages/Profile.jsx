import { useState } from 'react'

function Profile() {

    const [customer, setCustomer] = useState({
        firstName: 'Maya',
        middleName: 'Elise',
        lastName: 'Thompson',
        username: 'maya.thompson',
        email: 'maya.thompson@example.com',
        phone: '+1 (718) 555-0142',
        dob: '1998-07-06'
    })

    const [message, setMessage] = useState('')

    function handleChange(e) {
        setCustomer({
            ...customer,
            [e.target.name]: e.target.value
        })
    }

    function handleSave(e) {
        e.preventDefault()
        setMessage('Your profile has been updated successfully.')
    }

    return (
        <div className="profile-page">

            <h1>My Profile</h1>
            <p className="page-description">
                Your personal details and account preferences, in one place.
            </p>

            <div className="profile-summary">

                <div>
                    <h2>
                        {customer.firstName} {customer.middleName} {customer.lastName}
                    </h2>
                    <p>Customer ID · CUS-001284</p>
                    <span className="status">Account active</span>
                </div>

                <div className="wallet">
                    <span>Wallet balance</span>
                    <h2>$85.00</h2>
                    <small>Available for your next order</small>
                </div>

            </div>

            <form onSubmit={handleSave}>

                <section className="profile-section">

                    <h2>Personal information</h2>
                    <p>Keep your contact details up to date.</p>

                    <div className="profile-form">

                        <label>
                            First name
                            <input
                                name="firstName"
                                value={customer.firstName}
                                onChange={handleChange}
                                required
                            />
                        </label>

                        <label>
                            Middle name
                            <input
                                name="middleName"
                                value={customer.middleName}
                                onChange={handleChange}
                            />
                        </label>

                        <label>
                            Last name
                            <input
                                name="lastName"
                                value={customer.lastName}
                                onChange={handleChange}
                                required
                            />
                        </label>

                        <label>
                            Username
                            <input
                                name="username"
                                value={customer.username}
                                onChange={handleChange}
                                required
                            />
                        </label>

                        <label>
                            Email
                            <input
                                type="email"
                                name="email"
                                value={customer.email}
                                onChange={handleChange}
                                required
                            />
                        </label>

                        <label>
                            Phone number
                            <input
                                name="phone"
                                value={customer.phone}
                                onChange={handleChange}
                                required
                            />
                        </label>

                        <label>
                            Date of birth
                            <input
                                type="date"
                                name="dob"
                                value={customer.dob}
                                onChange={handleChange}
                                required
                            />
                        </label>

                    </div>

                    <div className="profile-buttons">
                        <button type="submit">Save Changes</button>
                        <button
                            type="reset"
                            className="cancel-button"
                            onClick={() => setMessage('')}
                        >
                            Cancel
                        </button>
                    </div>

                    {message && (
                        <p className="success-message">{message}</p>
                    )}

                </section>

            </form>

            <section className="profile-section">

                <h2>Active delivery address</h2>

                <div className="address-summary">
                    <div>
                        <strong>Home · 24 Maple Avenue, Apt 4B</strong>
                        <p>Brooklyn, NY 11201 · Zone ZN-001</p>
                        <small>Downtown Brooklyn</small>
                    </div>

                    <button className="cancel-button">
                        Manage Addresses
                    </button>
                </div>

            </section>

            <section className="profile-section">

                <h2>Sign-in settings</h2>

                <div className="address-summary">
                    <div>
                        <strong>Password</strong>
                        <p>Last updated: 12 Jun 2026</p>
                    </div>

                    <button className="cancel-button">
                        Change Password
                    </button>
                </div>

            </section>

        </div>
    )
}

export default Profile
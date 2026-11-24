function Addresses() {
    const addresses = [
        {
            id: 1,
            title: 'Home',
            address: '24 Maple Avenue, Apt 4B',
            city: 'Brooklyn, NY 11201',
            zone: 'Downtown Brooklyn',
            active: true,
        },
        {
            id: 2,
            title: 'Work',
            address: '150 Court Street, Floor 3',
            city: 'Brooklyn, NY 11201',
            zone: 'Downtown Brooklyn',
            active: false,
        },
    ]

    return (
        <div className="profile-page">
            <h1>My Addresses</h1>
            <p className="page-description">
                Manage your saved delivery addresses.
            </p>

            <section className="profile-section">
                <div className="address-header">
                    <div>
                        <h2>Saved addresses</h2>
                        <p>Choose where you want your orders delivered.</p>
                    </div>

                    <button className="add-address-button">
                        + Add New Address
                    </button>
                </div>

                <div className="addresses-list">
                    {addresses.map((address) => (
                        <div className="saved-address" key={address.id}>
                            <div>
                                <h3>
                                    {address.title}
                                    {address.active && (
                                        <span className="status">Active</span>
                                    )}
                                </h3>

                                <p>{address.address}</p>
                                <p>{address.city}</p>
                                <small>{address.zone}</small>
                            </div>

                            <div className="address-actions">
                                {!address.active && (
                                    <button className="cancel-button">
                                        Set as Active
                                    </button>
                                )}

                                <button className="cancel-button">
                                    Edit
                                </button>

                                <button className="delete-button">
                                    Delete
                                </button>
                            </div>
                        </div>
                    ))}
                </div>
            </section>
        </div>
    )
}

export default Addresses
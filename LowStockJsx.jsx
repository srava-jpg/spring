
import React, { useEffect, useState } from "react";

function LowStock() {

    const [products, setProducts] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    useEffect(() => {

        fetch("http://localhost:9998/stock/findLowStock")

            .then(response => {
                if (!response.ok) {
                    throw new Error("Unable to fetch stock details");
                }
                return response.json();
            })

            .then(data => {
                setProducts(data);
                setLoading(false);
            })

            .catch(error => {
                setError(error.message);
                setLoading(false);
            });

    }, []);

    return (
        <div className="container mt-5">

            <h2 className="text-danger mb-4">
                <i className="bi bi-exclamation-triangle"></i>
                {" "}Low Stock Alerts
            </h2>

            {loading && (
                <div className="alert alert-info">
                    Loading stock details...
                </div>
            )}

            {error && (
                <div className="alert alert-danger">
                    {error}
                </div>
            )}

            {!loading && !error && products.length === 0 && (
                <div className="alert alert-success">
                    All products have sufficient stock!
                </div>
            )}

            {!loading && !error && products.length > 0 && (

                <table className="table table-bordered table-hover">

                    <thead className="table-dark">
                        <tr>
                            <th>Product ID</th>
                            <th>Product Name</th>
                            <th>Quantity</th>
                            <th>Minimum Stock</th>
                            <th>Status</th>
                        </tr>
                    </thead>

                    <tbody>
                        {products.map(product => (
                            <tr key={product.productId}>

                                <td>{product.productId}</td>

                                <td>{product.productName}</td>

                                <td>{product.quantity}</td>

                                <td>{product.minStock}</td>

                                <td>
                                    <span className="badge bg-danger">
                                        Low Stock
                                    </span>
                                </td>

                            </tr>
                        ))}
                    </tbody>

                </table>
            )}

        </div>
    );
}

export default LowStock;

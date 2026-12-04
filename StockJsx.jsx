
import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import "./StockCss.css";


function Stock() {
    const navigate = useNavigate();
    const API_URL = "http://localhost:9998/stock";

    const [productId, setProductId] = useState("");
    const [quantity, setQuantity] = useState("");
    const [movementType, setMovementType] = useState("IN");

    const [movements, setMovements] = useState([]);
    const [loading, setLoading] = useState(false);
    const [message, setMessage] = useState("");

    // Load all stock movements when page opens
    useEffect(() => {
        fetchMovements();
    }, []);

    // Fetch all stock movements
    const fetchMovements = async () => {

        try {
            setLoading(true);

            const response = await fetch(`${API_URL}/all`);

            if (!response.ok) {
                throw new Error("Unable to fetch stock movements");
            }

            const data = await response.json();

            setMovements(data);

        } catch (error) {
            setMessage(error.message);
        } finally {
            setLoading(false);
        }
    };

    // Stock IN / OUT operation
    const handleStockOperation = async (e) => {

        e.preventDefault();

        if (!productId || !quantity) {
            setMessage("Please enter Product ID and Quantity");
            return;
        }

        if (Number(quantity) <= 0 ||
            !Number.isInteger(Number(quantity))) {
            setMessage("Quantity must be a positive whole number");
            return;
        }

        try {

            setMessage("");

            const endpoint =
                movementType === "IN" ? "in" : "out";

            const response = await fetch(
                `${API_URL}/${endpoint}/${productId}/${quantity}`,
                {
                    method: "POST"
                }
            );

            const result = await response.text();

            if (!response.ok) {
                throw new Error(result || "Stock operation failed");
            }

            setMessage(result);

            setProductId("");
            setQuantity("");

            // Refresh movement history
            fetchMovements();

        } catch (error) {
            setMessage(error.message);
        }
    };

    // Search movements by Product ID
    const searchProductHistory = async () => {

        if (!productId) {
            setMessage("Enter Product ID to search");
            return;
        }

        try {

            const response = await fetch(
                `${API_URL}/product/${productId}`
            );

            if (!response.ok) {
                throw new Error("Unable to find product history");
            }

            const data = await response.json();

            setMovements(data);
            setMessage("Product history loaded successfully");

        } catch (error) {
            setMessage(error.message);
        }
    };

    // Filter Stock IN
    const showStockIn = async () => {

        try {
            const response = await fetch(`${API_URL}/in`);

            if (!response.ok) {
                throw new Error("Unable to fetch Stock IN records");
            }

            const data = await response.json();
            setMovements(data);

        } catch (error) {
            setMessage(error.message);
        }
    };

    // Filter Stock OUT
    const showStockOut = async () => {

        try {
            const response = await fetch(`${API_URL}/out`);

            if (!response.ok) {
                throw new Error("Unable to fetch Stock OUT records");
            }

            const data = await response.json();
            setMovements(data);

        } catch (error) {
            setMessage(error.message);
        }
    };

    return (

        <div className="stock-container">

            <h1>Stock Management</h1>

            <p className="stock-subtitle">
                Manage stock IN, stock OUT and inventory movements
            </p>

            {/* Stock IN / OUT Form */}

            <div className="stock-form">

                <h2>Stock Operations</h2>

                <form onSubmit={handleStockOperation}>

                    <label>Product ID</label>

                    <input
                        type="number"
                        value={productId}
                        onChange={(e) =>
                            setProductId(e.target.value)
                        }
                        placeholder="Enter Product ID"
                    />

                    <label>Quantity</label>

                    <input
                        type="number"
                        min="1"
                        step="1"
                        value={quantity}
                        onChange={(e) =>
                            setQuantity(e.target.value)
                        }
                        placeholder="Enter Quantity"
                    />

                    <label>Movement Type</label>

                    <select
                        value={movementType}
                        onChange={(e) =>
                            setMovementType(e.target.value)
                        }
                    >
                        <option value="IN">Stock IN</option>
                        <option value="OUT">Stock OUT</option>
                    </select>

                    <button type="submit">
                        {movementType === "IN"
                            ? "Add Stock"
                            : "Remove Stock"}
                    </button>

                </form>

                {message && (
                    <p className="stock-message">
                        {message}
                    </p>
                )}

            </div>

            {/* Stock History */}

            <div className="stock-history">

                <h2>Stock Movement History</h2>

                <div className="stock-actions">

                    <button onClick={fetchMovements}>
                        All Movements
                    </button>

                    <button onClick={showStockIn}>
                        Stock IN
                    </button>

                    <button onClick={showStockOut}>
                        Stock OUT
                    </button>

                    <button onClick={searchProductHistory}>
                        Search Product
                    </button>

                     <button
    onClick={() => navigate("/inventory")}
    className="go-stock-btn-success"
>
    Go to Products
</button>

<button
    onClick={() => navigate("/LowStock")}
    className="go-stock-btn-success"
>
    Go to low stocks
</button>
                </div>

                {loading ? (
                    <p>Loading stock movements...</p>
                ) : (

                    <table>

                        <thead>
                            <tr>
                                <th>Movement ID</th>
                                <th>Product ID</th>
                                <th>Product Name</th>
                                <th>Movement Type</th>
                                <th>Quantity</th>
                                <th>Movement Date</th>
                                <th>Remarks</th>
                            </tr>
                        </thead>

                        <tbody>

                            {movements.length > 0 ? (

                                movements.map((item) => (

                                    <tr key={item.movementId}>

                                        <td>{item.movementId}</td>

                                        <td>
                                            {item.product?.productId}
                                        </td>

                                        <td>
                                            {item.product?.productName}
                                        </td>

                                        <td>
                                            <span className={
                                                item.movementType === "IN"
                                                    ? "stock-in"
                                                    : "stock-out"
                                            }>
                                                {item.movementType}
                                            </span>
                                        </td>

                                        <td>{item.quantity}</td>

                                        <td>
                                            {item.movementDate
                                                ? new Date(
                                                    item.movementDate
                                                ).toLocaleString()
                                                : "-"}
                                        </td>

                                        <td>{item.remarks || "-"}</td>

                                    </tr>

                                ))

                            ) : (

                                <tr>
                                    <td colSpan="7">
                                        No stock movements found
                                    </td>
                                </tr>

                            )}

                        </tbody>

                    </table>

                )}

            </div>

        </div>
    );
}

export default Stock;

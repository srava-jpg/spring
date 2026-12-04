
import React, { useState, useEffect } from "react";
import {BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer} from "recharts";
import "./SalesPageCss.css";
import { useNavigate } from "react-router-dom";

//React – Click Save Sale
// Spring Boot – Receive Product ID and Quantity
// ProductRepository – Find the product
// SalesService – Calculate total and update stock
// MySQL – Save the sale record
// React – Refresh and display Sales History 

function Sales() {

    const navigate = useNavigate();     {/* To navigate to stock page we use this by importing useNavigate. And we also select button to redirect to stock page */}
    const [bestSellingProducts, setBestSellingProducts] = useState([]);
    const API_URL = "http://localhost:9998/sales";

    const [sale, setSale] = useState({
        productId: "",
        quantitySold: ""
    });

    // Daily Sales Comparison States
const [dailyComparison, setDailyComparison] = useState({
    todayRevenue: 0,
    yesterdayRevenue: 0,
    percentageChange: 0,
    dailySales: []
});

// Fetch Daily Sales Comparison
const fetchDailyComparison = async () => {
    try {
        const response = await fetch(
            `${API_URL}/daily-comparison`
        );

        if (!response.ok) {
            throw new Error("Unable to fetch daily sales comparison");
        }

        const data = await response.json();

        setDailyComparison(data);

    } catch (error) {
        console.error("Daily comparison error:", error);
    }
};

const fetchBestSellingProducts = async () => {
    try {
        const response = await fetch(
            "http://localhost:9998/sales/bestSellingProducts"
        );

        if (!response.ok) {
            throw new Error("Failed to fetch best-selling products");
        }

        const data = await response.json();
        setBestSellingProducts(data);

    } catch (error) {
        console.error("Error fetching best-selling products:", error);
    }
};
useEffect(() => {
    refreshSales();
    fetchBestSellingProducts();
}, []);

    const [sales, setSales] = useState([]);
    const [totalSales, setTotalSales] = useState(0);

    const [showForm, setShowForm] = useState(false);
    const [loading, setLoading] = useState(false);
    const [errorMessage, setErrorMessage] = useState("");

    // Fetch all sales records
    const fetchSales = async () => {
        try {
            setLoading(true);

            const response = await fetch(`${API_URL}/all`);

            if (!response.ok) {
                throw new Error("Unable to fetch sales");
            }

            const data = await response.json();

            setSales(data);

        } catch (error) {
            console.error("Error fetching sales:", error);
        } finally {
            setLoading(false);
        }
    };

    // Fetch total sales amount
    const fetchTotalSales = async () => {
        try {
            const response = await fetch(`${API_URL}/totalSales`);

            if (!response.ok) {
                throw new Error("Unable to fetch total sales");
            }

            const data = await response.json();

            setTotalSales(data);

        } catch (error) {
            console.error("Total sales error:", error);
        }
    };

    // Refresh sales data
    const refreshSales = async () => {
    await Promise.all([
        fetchSales(),
        fetchTotalSales(),
        fetchDailyComparison()
    ]);
};

    // Load sales when page opens
    useEffect(() => {
        refreshSales();
    }, []);

    // Handle input changes
    const handleChange = (e) => {

        const { name, value } = e.target;

        setSale(prev => ({
            ...prev,
            [name]: value
        }));
    };

    // Record a new sale
    const handleRecordSale = async () => {

        try {

            if (!sale.productId || !sale.quantitySold) {
                alert("Please enter Product ID and Quantity Sold");
                return;
            }

            if (
                Number(sale.productId) <= 0 ||
                Number(sale.quantitySold) <= 0
            ) {
                alert("Enter valid Product ID and Quantity");
                return;
            }

            const saleData = {
                productId: Number(sale.productId),
                quantitySold: Number(sale.quantitySold)
            };

            const response = await fetch(
                `${API_URL}/create`,
                {
                    method: "POST",

                    headers: {
                        "Content-Type": "application/json"
                    },

                    body: JSON.stringify(saleData)
                }
            );

            if (!response.ok) {
                const errorMessage = await response.text();

                throw new Error(
                    errorMessage || "Sale creation failed"
                );
            }

            alert("Sale recorded successfully!");

            // Refresh sales history and total amount
            await refreshSales();

            // Clear input fields
            setSale({
                productId: "",
                quantitySold: ""
            });

            setShowForm(false);

        } catch (error) {

            console.error("Sale error:", error);

            setErrorMessage(error.message || "Something went wrong while processing the sale.");
        }
    };

    return (

        <div className="sales-page">

            {/* Page Header */}

            <div className="sales-header">

                <div>
                    <h2>Sales Management</h2>

                    <p>
                        Manage sales transactions and view sales history.
                    </p>
                </div>

                <button
                    className="sales-add-btn"
                    onClick={() => setShowForm(true)}
                >
                    + Record Sale
                </button>

            </div>


            {/* Sales Statistics */}

            <section className="sales-stats">

                <div className="sales-stat-card">

                    <div className="sales-icon">💰</div>

                    <p>Total Sales</p>

                    <h2>
                        ₹{Number(totalSales).toLocaleString("en-IN")}
                    </h2>

                </div>


                <div className="sales-stat-card">

                    <div className="sales-icon">🛒</div>

                    <p>Total Transactions</p>

                    <h2>{sales.length}</h2>

                </div>


                <div className="sales-stat-card">

                    <div className="sales-icon">📦</div>

                    <p>Total Items Sold</p>

                    <h2>
                        {sales.reduce(
                            (sum, item) =>
                                sum + Number(item.quantitySold || 0),
                            0
                        )}
                    </h2>

                </div>

            </section>

                        {/* Daily Sales Comparison */}

<section className="daily-comparison">

    <h3>Daily Sales Comparison</h3>

    <p>Compare today's revenue with yesterday's revenue.</p>

    <div className="comparison-cards">

        {/* Today's Revenue */}

        <div className="comparison-card today-card">

            <div className="sales-icon">💰</div>

            <p>Today's Revenue</p>

            <h2>
                ₹{Number(
                    dailyComparison.todayRevenue
                ).toLocaleString("en-IN")}
            </h2>

        </div>


        {/* Yesterday's Revenue */}

        <div className="comparison-card yesterday-card">

            <div className="sales-icon">📅</div>

            <p>Yesterday's Revenue</p>

            <h2>
                ₹{Number(
                    dailyComparison.yesterdayRevenue
                ).toLocaleString("en-IN")}
            </h2>

        </div>


        {/* Percentage Change */}

        <div className="comparison-card growth-card">

            <div className="sales-icon">
                {dailyComparison.percentageChange >= 0 ? "📈" : "📉"}
            </div>

            <p>Revenue Growth</p>

            <h2 className={
                dailyComparison.percentageChange >= 0
                    ? "growth-positive"
                    : "growth-negative"
            }>
                {Number(
                    dailyComparison.percentageChange
                ).toFixed(2)}%
            </h2>

            <span>
                {dailyComparison.percentageChange > 0
                    ? "Increased compared to yesterday"
                    : dailyComparison.percentageChange < 0
                    ? "Decreased compared to yesterday"
                    : "No change"}
            </span>

        </div>

    </div>


    {/* Seven Days Sales Chart */}

    <div className="daily-chart">

        <h3>Last 7 Days Sales Trend</h3>

        <ResponsiveContainer width="100%" height={350}>

            <BarChart
                data={dailyComparison.dailySales}
                margin={{
                    top: 20,
                    right: 30,
                    left: 20,
                    bottom: 10
                }}
            >

                <CartesianGrid strokeDasharray="3 3" />

                <XAxis dataKey="date" />

                <YAxis />

                <Tooltip
                    formatter={(value) =>
                        `₹${Number(value).toLocaleString("en-IN")}`
                    }
                />

                <Bar
                    dataKey="revenue"
                    fill="#3498db"
                    name="Daily Revenue"
                    radius={[6, 6, 0, 0]}
                />

            </BarChart>

        </ResponsiveContainer>

    </div>

</section>

            {/* Record Sale Form */}

            {showForm && (

                <div className="sales-form">

                    <h3>Record New Sale</h3>

                    <input
                        type="number"
                        name="productId"
                        value={sale.productId}
                        onChange={handleChange}
                        placeholder="Enter Product ID"
                    />

                    <input
                        type="number"
                        name="quantitySold"
                        value={sale.quantitySold}
                        onChange={handleChange}
                        placeholder="Enter Quantity Sold"
                    />

                    <div className="sales-form-buttons">

                        <button
                            className="sales-save-btn"
                            onClick={handleRecordSale}
                        >
                            Save Sale
                        </button>

                        <button
                            className="sales-cancel-btn"
                            onClick={() => {
                                setShowForm(false);

                                setSale({
                                    productId: "",
                                    quantitySold: ""
                                });
                            }}
                        >
                            Cancel
                        </button>

                    </div>

                        {errorMessage && (
    <div className="alert alert-danger mt-3">
        {errorMessage}
    </div>
)}
                </div>

            )}

            <div className="best-selling-section">

    <div className="section-header">
        <div>
            <h2>Best-Selling Products</h2>
            <p>Products ranked by total quantity sold</p>
        </div>
    </div>

    <div className="best-selling-list">

        {bestSellingProducts.length > 0 ? (

            bestSellingProducts.slice(0, 5).map((product, index) => (

                <div className="best-selling-item" key={product.productId}>

                    <div className="product-rank">
                        {index + 1}
                    </div>

                    <div className="product-details">
                        <h4>{product.productName}</h4>
                        <p>Product ID: {product.productId}</p>
                    </div>

                    <div className="product-sales">
                        <h3>{product.totalQuantitySold}</h3>
                        <span>Units Sold</span>
                    </div>

                </div>

            ))

        ) : (

            <p className="no-sales">
                No sales records available.
            </p>

        )}

    </div>

</div>
            {/* Sales History Table */}

            <section className="sales-table-section">

                <div className="sales-table-header">

                    <div>
                        <h3>Sales History</h3>

                        <p>
                            Overview of all recorded sales
                        </p>
                    </div>

                    <button
                        className="sales-refresh-btn"
                        onClick={refreshSales}
                    >
                        Refresh Sales →
                    </button>

                </div>


                <div className="sales-table-container">

                    <table>

                        <thead>

                            <tr>
                                <th>SALE ID</th>
                                <th>PRODUCT ID</th>
                                <th>PRODUCT NAME</th>
                                <th>QUANTITY SOLD</th>
                                <th>UNIT PRICE</th>
                                <th>TOTAL AMOUNT</th>
                                <th>SALE DATE</th>
                            </tr>

                        </thead>


                        <tbody>

                            {loading ? (

                                <tr>
                                    <td colSpan="7">
                                        Loading sales...
                                    </td>
                                </tr>

                            ) : sales.length === 0 ? (

                                <tr>
                                    <td colSpan="7">
                                        No sales records found.
                                    </td>
                                </tr>

                            ) : (

                                sales.map((item) => (

                                    <tr key={item.saleId}>

                                        <td>{item.saleId}</td>

                                        <td>{item.productId}</td>

                                        <td>{item.productName}</td>

                                        <td>{item.quantitySold}</td>

                                        <td>
                                            ₹{Number(item.unitPrice).toLocaleString("en-IN")}
                                        </td>

                                        <td>
                                            ₹{Number(item.totalAmount).toLocaleString("en-IN")}
                                        </td>

                                        <td>{item.saleDate}</td>

                                    </tr>

                                ))

                            )}

                        </tbody>

                    </table>

                </div>


                <div className="sales-table-footer">

                    <span>
                        Showing {sales.length} transactions
                    </span>

                            <button
    onClick={() => navigate("/stock")}
    className="go-product-btn-primary"
>
    Go to Stock
</button>

<button
    onClick={() => navigate("/inventory")}
    className="go-product-btn-primary"
>
    Go to Products
</button>
                </div>

            </section>

        </div>
    );
}

export default Sales;

import React, { useState, useEffect } from "react";
import "./FrontendPageCss.css";
import { useNavigate } from 'react-router-dom';

{/* For adding product :  
    Step 1: User clicks Add Product. This calls your addProduct() function. This function initialise all columns as empty. And we keep "setShowProductDetails(true)". So it displays the input becuase we know setShowProductDetails && <input type="name"/> 
    Step 2: User enters product details. Then "handleChange()" function captures these values because in <input onChange={handleChange}/> 
    Step 3: User clicks Save Product button it contains "handleSaveProduct()" function. Firstly it stores the current data And it sends a post request
    Step 4: Spring Boot saves the product 
    Step 5: Display the newly added product.  After the POST request succeeds, React calls: "await refreshInventory();". "fetchProducts()"" retrieves the updated product list from MySQL. */}
function FrontendPage() {

    const [product, setProduct] = useState({
    productName: "",
    price: "",
    quantity: "",
    category: "",
    minStock: 5,
    supplierId: ""
});
useEffect(() => {
    refreshInventory();
}, []);

    const [deleteProductId, setDeleteProductId] = useState("");     // Intially productId is empty. Our entered id goes to controller
    const [showDeleteForm, setShowDeleteForm] = useState(false);    
    const [productId, setProductId] = useState("");   /*  productId → stores the ID of the product you want to update. */

    const [showForm, setShowForm] = useState(false);     /*  showForm → controls whether the input form is displayed.  */
    const [updateMode, setUpdateMode]= useState(false);
    const [showProductDetails, setShowProductDetails] = useState(false);
    const [products, setProducts] = useState([]);
    const [totalStock, setTotalStock] = useState(0);
    const [lowStockProducts, setLowStockProducts] = useState([]);   // This state stores the low-stock products received from Spring Boot.
    const [loading, setLoading] = useState(false);
   
    const fetchProducts = async () => {
    try {
        setLoading(true);

        const response = await fetch(
            "http://localhost:9998/products/all"
        );

        if (!response.ok) {
            throw new Error("Unable to fetch products");
        }

        const data = await response.json();

        setProducts(data);

    } catch (error) {
        console.error("Error fetching products:", error);
    } finally {
        setLoading(false);
    }
};

    const fetchDashboardStats = async () => {
    try {
        const [stockResponse, lowStockResponse] =
            await Promise.all([
                fetch("http://localhost:9998/products/totalStock"),
                fetch("http://localhost:9998/products/findLowStock")
            ]);

        if (!stockResponse.ok || !lowStockResponse.ok) {
            throw new Error("Unable to fetch stock statistics");
        }

        const stockData = await stockResponse.json();
        const lowStockData = await lowStockResponse.json();

        setTotalStock(stockData);
        setLowStockProducts(lowStockData);

    } catch (error) {
        console.error("Dashboard statistics error:", error);
    }
};

    const refreshInventory = async () => {
    await Promise.all([
        fetchProducts(),
        fetchDashboardStats()
    ]);
};
    {/* Handle Input Changes. For example, React stores the details in the product state. */}
   const handleChange = (e) => {

    const { name, value } = e.target;

    const numericFields = [
        "price",
        "quantity",
        "minStock",
        "supplierId"
    ];

    setProduct(prev => ({
        ...prev,

        [name]: numericFields.includes(name)
            ? value === "" ? "" : Number(value)
            : value
    }));
};


    {/* Update Product */}
   const update = async () => {

    if (!productId) {
        alert("Please enter Product ID");
        return;
    }

    try {

        const productData = {
            productName: product.productName,
            category: product.category,
            price: Number(product.price),
            quantity: Number(product.quantity),
            minStock: Number(product.minStock),

            supplier: product.supplierId
                ? {
                    supplierId: Number(product.supplierId)
                  }
                : null
        };

        const response = await fetch(
            `http://localhost:9998/products/update/${productId}`,
            {
                method: "PUT",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify(productData)
            }
        );

        if (!response.ok) {
            const errorMessage = await response.text();

            throw new Error(
                errorMessage || "Product update failed"
            );
        }

        alert("Product updated successfully!");

        // Refresh frontend table
        await refreshInventory();

        setShowForm(false);
        setUpdateMode(false);
        setShowProductDetails(false);
        setProductId("");

    } catch (error) {

        console.error(error);

        alert(error.message);

    }
};

{/* "getProductById" This function goes to controller which is having retrieve as endpoint in the controller and gets the data from database by using "fetch()". No we get that data by using setProduct(). And we make "setShowProductDetails(true);" to make the products visible   */}
  const getProductById = async () => {

    if (!productId) {
        alert("Please enter Product ID");
        return;
    }

    try {

        const response = await fetch(
            `http://localhost:9998/products/retrieve/${productId}`
        );

        if (!response.ok) {
            throw new Error("Product not found");
        }

        const data = await response.json();

        setProduct({
            productName: data.productName,
            price: data.price,
            quantity: data.quantity,
            category: data.category,
            minStock: data.minStock,
            supplierId: data.supplier?.supplierId ?? ""
        });

        setShowProductDetails(true);

    } catch (error) {

        console.error(error);

        alert(error.message);

        setShowProductDetails(false);

    }
};

{/* if (!deleteProductId) {  throw new Error("Please enter Product ID");   When the input form is empty then it shows this error like enter product Id  */}
const deleteProduct = async () => {

    try {

        if (!deleteProductId) {
            throw new Error("Please enter Product ID");
        }

        const response = await fetch(
            `http://localhost:9998/products/delete/${deleteProductId}`,
            {
                method: "DELETE"
            }
        );

        if (!response.ok) {
            throw new Error("Product deletion failed");
        }

        alert("Product deleted successfully!");

        // Refresh the frontend table
        await refreshInventory();

        setDeleteProductId("");

        setShowDeleteForm(false);

    } catch (error) {

        console.error(error);

        alert(error.message);

    }
};
    /* Add Product Button */
    const addProduct = () => {

    setProduct({
        productName: "",
        price: "",
        quantity: "",
        category: "",
        minStock: 5,
        supplierId: ""
    });
    setProductId("");
    setUpdateMode(false);
    setShowProductDetails(true);
    setShowForm(true);
};

    const handleSaveProduct = async () => {

    try {

        const productData = {
            productName: product.productName,
            category: product.category,
            price: Number(product.price),
            quantity: Number(product.quantity),
            minStock: Number(product.minStock),

            supplier: product.supplierId
                ? {
                    supplierId: Number(product.supplierId)
                  }
                : null
        };

{/* Fetch - It communicates with the backend. It can send HTTP requests such as GET, POST, PUT, and DELETE. 
    "JSON.stringify(productData)". Normally react contains "Javascript object" because it used javascript code Whereas springboot uses "java object". And They communicate using a common data format called "JSON". So we use JSON.stringify(productData) which converts "Converts JavaScript object into JSON text". Then the springboot recieves JSON data andconverts into java object "@RequestBody" */}
        const response = await fetch(
            "http://localhost:9998/products/create",
            {
                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify(productData)
            }
        );

        if (!response.ok) {
            const errorMessage = await response.text();

            throw new Error(
                errorMessage || "Failed to add product"
            );
        }

        alert("Product added successfully!");

        // IMPORTANT: Refresh the webpage data
        await refreshInventory();

        setShowForm(false);
        setShowProductDetails(false);

        setProduct({
            productName: "",
            price: "",
            quantity: "",
            category: "",
            minStock: 5,
            supplierId: ""
        });

    } catch (error) {

        console.error("Error adding product:", error);

        alert(error.message);

    }
};

const navigate = useNavigate(); {/* It is ued to navigate Sales webpage */}
    return (
        <div className="dashboard">

            {/* Sidebar */}
            <aside className="sidebar">
                <div className="logo">
                    <span>📦</span>
                    <h2>Smart Store</h2>
                </div>

                <p className="menu-title">MAIN MENU</p>

                <nav>
                    <a className="active" href="/">📊 Dashboard</a>
                    <a href="/">📦 Products</a>
                    <a href="/">🏷️ Categories</a>
                    <a href="/">🚚 Suppliers</a>
                    <a href="/">🛒 Purchases</a>
                    <a href="/">📋 Stock Management</a>
                    <a href="/">📈 Reports</a>
                </nav>

                <div className="sidebar-bottom">
                    <a href="/">⚙️ Settings</a>

                    <div className="user-profile">
                        <div className="avatar">AD</div>

                        <div>
                            <h4>Admin User</h4>
                            <span>Administrator</span>
                        </div>
                    </div>
                </div>
            </aside>

            {/* Main Content */}
            <main className="main-content">

                {/* Header */}
                <header className="topbar">
                    <div>
                        <h2>Dashboard</h2>
                        <p>
                            Welcome back! Here's what's happening in your store.
                        </p>
                    </div>

                    <div className="top-actions">
                        <input type="text" placeholder="Search products..." />
                        <button className="notification">🔔</button>
                        <div className="header-avatar">AD</div>
                    </div>
                </header>

                {/* Statistics */}
                <section className="stats-grid">

                    <div className="stat-card">
                        <div className="stat-icon blue">📦</div>
                        <p>Total Products</p>
                       <h2>{products.length}</h2>
                        <span className="positive">
                            +12% from last month
                        </span>
                    </div>

                    <div className="stat-card">
                        <div className="stat-icon green">📊</div>
                        <p>Available Stock</p>
                        <h2>{totalStock.toLocaleString("en-IN")}</h2>
                        <span className="positive">
                            +8% from last month
                        </span>
                    </div>

                    <div className="stat-card">
                        <div className="stat-icon orange">⚠️</div>
                        <p>Low Stock Alerts</p>
                        <h2>{lowStockProducts.length}</h2>
                        <span className="warning">
                            Requires attention
                        </span>
                    </div>

                    <div className="stat-card">
                        <div className="stat-icon purple">🛒</div>
                        <p>Total Orders</p>
                        <h2>85</h2>
                        <span className="positive">
                            +15% from last month
                        </span>
                    </div>

                </section>

                {/* Inventory Section */}
                <section className="inventory-section">

                    <div className="section-header">

                        <div>
                            <h2>Recent Inventory</h2>
                            <p>
                                Overview of your recently added products
                            </p>
                        </div>

                        {/* Add Product Button */}
{/* Click Add Product -> addProduct() -> Form opens with empty fields -> Enter product details -> Click Save Product -> handleSaveProduct() -> fetch() POST request -> Spring Boot Controller -> ProductServiceImpl -> productRepository.save(product) -> MySQL Database*/}
                        <button
                            className="primary-btn"
                            onClick={addProduct}
                        >
                            + Add Product
                        </button>

{/*   Click Delete Product.
An input field appears because we set setShowDeleteForm(true). Then it goes to showDeleteForm && (
Enter the Product ID (for example, 3).
Click the Delete button.
The product with ID 3 gets deleted from your MySQL database.   */}

                         <button className ="primary-btn" onClick={() => setShowDeleteForm(true)}>
                            Delete Product
                        </button>
                         
                        <button className="primary-btn"
                        onClick={() => {
                            setShowForm(false);
                            setShowDeleteForm(false);
                            setShowProductDetails(false);
                            setUpdateMode(false);
                            setProductId("");
                            setDeleteProductId("");
                        }}>   Cancel
                        </button>

{/* setShowForm(true)	        - Displays the update form
setUpdateMode(true)	            - Sets the update-mode flag
setShowProductDetails(false)	- Hides product details initially
setProductId("")	            - Clears the previous Product ID   */}
{/* Step 1 – Click the Update button */}
                        <button
                            className="primary-btn"  onClick={() => {
                            setShowForm(true);
                            setUpdateMode(true);
                            setShowProductDetails(false);
                            setProductId("");  }}>    Update
                        </button>

{/* Step 3 – Fetch existing product using GET */}
                        <button className="primary-btn"  onClick={getProductById}>
                            Find Product
                        </button>
                    </div>

{/* Initially, productId is empty.  When you enter 101 in the input. Then "onChange={(e) => setProductId(e.target.value)}" here onChange event updates the productId with 101 using setProductId. This ID will be used to identify which product should be updated in the database.
    Whereas for other columns in the tables instead of using a separate state variable, we are using an object called product like "value={product.productName}". The input displays the current product name stored in the product state.
    {handleChange}  - Whenever the user changes the product name, the handleChange function executes. These all are same process but here we are using product object instead of arrow function
*/ }
                    {/* Product Form */}
{/*  Step 2 – Enter Product ID and click Find Product. "onChange={(e) => setProductId(e.target.value)}". This updates the React state with the entered ID  */}
                    {showForm && (
    <div className="product-form">

        {/* Product ID only in Update mode */}
        {updateMode && (
            <>
                <input
                    className="field"
                    type="number"
                    value={productId}
                    onChange={(e) => setProductId(e.target.value)}
                    placeholder="Product ID"
                />

                <button
                    type="button"
                    className="primary-btn"
                    onClick={getProductById}
                >
                    Find Product
                </button>
            </>
        )}

        {/* Product fields */}
        {showProductDetails && (
            <>
                <input
                    className="field"
                    type="text"
                    name="productName"
                    value={product.productName}
                    onChange={handleChange}
                    placeholder="Product Name"
                />

                <input
                    className="field"
                    type="number"
                    name="price"
                    value={product.price}
                    onChange={handleChange}
                    placeholder="Price"
                />

                <input
                    className="field"
                    type="number"
                    name="quantity"
                    value={product.quantity}
                    onChange={handleChange}
                    placeholder="Quantity"
                />

                <input
                    className="field"
                    type="text"
                    name="category"
                    value={product.category}
                    onChange={handleChange}
                    placeholder="Category"
                />

                <input
                    className="field"
                    type="number"
                    name="minStock"
                    value={product.minStock}
                    onChange={handleChange}
                    placeholder="Minimum Stock"
                />

                <input className="field" 
                    type="number" 
                    name="supplierId" value={product.supplierId}
                    onChange={handleChange}
                    placeholder="Supplier ID (optional)"
                />

                {updateMode ? (
                    <button
                        type="button"
                        className="primary-btn"
                        onClick={update}
                    >
                        Update Product
                    </button>
                ) : (
                    <button
                        type="button"
                        className="primary-btn"
                        onClick={handleSaveProduct}
                    >
                        Save Product
                    </button>
                )}
            </>
        )}

    </div>
)}
{/* value={deleteProductId}     - displays the entered ID.
onChange                        - updates the state whenever you type.
setDeleteProductId(e.target.value)  - stores the ID.*/}
{showDeleteForm && (
    <div className="product-form">

        <input
            type="number"
            value={deleteProductId}
            onChange={(e) => setDeleteProductId(e.target.value)}
            placeholder="Enter Product ID"
        />

        <button onClick={deleteProduct}>
            Delete
        </button>      
    </div>
)}
                    {/* Product Table */}
                    
{/* Product Table */}

<div className="table-container">

    <table>

        <thead>
            <tr>
                <th>PRODUCT ID</th>
                <th>PRODUCT NAME</th>
                <th>CATEGORY</th>
                <th>PRICE</th>
                <th>QUANTITY</th>
                <th>MIN STOCK</th>
                <th>STATUS</th>
            </tr>
        </thead>

        <tbody>

            {loading ? (

                <tr>
                    <td colSpan="7">
                        Loading products...
                    </td>
                </tr>

            ) : products.length === 0 ? (

                <tr>
                    <td colSpan="7">
                        No products found in database.
                    </td>
                </tr>

            ) : (

                products.map((item) => {

                    const status =
                        item.quantity === 0
                            ? "Out of Stock"
                            : item.quantity <= item.minStock
                            ? "Low Stock"
                            : "In Stock";

                    return (

                        <tr key={item.productId}>

                            <td>{item.productId}</td>

                            <td>{item.productName}</td>

                            <td>{item.category}</td>

                            <td>
                                ₹{Number(item.price).toLocaleString("en-IN")}
                            </td>

                            <td>{item.quantity}</td>

                            <td>{item.minStock}</td>

                            <td>

                                <span
                                    className={
                                        status === "In Stock"
                                            ? "status available"
                                            : status === "Low Stock"
                                            ? "status low"
                                            : "status out"
                                    }
                                >
                                    {status}
                                </span>

                            </td>

                        </tr>

                    );

                })

            )}

        </tbody>

    </table>

</div>

<div className="table-footer">

    <span>
        Showing {products.length} products
    </span>

    <button onClick={fetchProducts}>
        Refresh Products →
    </button>

</div>

                </section>

                {/* Bottom Sections */}
                <section className="bottom-grid">

                    
<div className="bottom-card">

    <div className="bottom-heading">
        <h3>⚠️ Stock Alerts</h3>
        <a href="/">View All</a>
    </div>

    {lowStockProducts.length === 0 ? (

        <p>No low stock products.</p>

    ) : (

        lowStockProducts.map((item) => (

            <div
                className="alert-item"
                key={item.productId}
            >

                <div>
                    <h4>{item.productName}</h4>

                    <p>
                        Only {item.quantity} units remaining
                    </p>
                </div>

                <span className="alert-count">
                    {item.quantity} Left
                </span>

            </div>

                
        ))

    )}

</div>


                </section>

                <button
    className="btn btn-success btn-lg"
    onClick={() => navigate('/sales')}
>
    Go to Sales
</button>
                <footer>
                    © 2026 Smart Store Inventory Management System
                </footer>

            </main>

        </div>
    );
}

export default FrontendPage;
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>ShopEasy - Cart</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
    <header>
        <h1>ShopEasy</h1>
        <nav>
            <a href="products">Products</a>
            <a href="cart">Cart</a>
        </nav>
    </header>
    <main>
        <h2>Your Cart</h2>
        <c:choose>
            <c:when test="${empty cart}">
                <p>Your cart is empty. <a href="products">Go shopping</a></p>
            </c:when>
            <c:otherwise>
                <table class="cart-table">
                    <tr><th>Product</th><th>Qty</th><th>Price</th></tr>
                    <c:forEach var="entry" items="${cart}">
                        <c:set var="product" value="${productService.getProductById(entry.key).get()}"/>
                        <tr>
                            <td><c:out value="${product.name}"/></td>
                            <td><c:out value="${entry.value}"/></td>
                            <td>Rs. <c:out value="${product.price}"/></td>
                        </tr>
                    </c:forEach>
                </table>
                <h3>Total: Rs. <c:out value="${total}"/></h3>
            </c:otherwise>
        </c:choose>
    </main>
</body>
</html>

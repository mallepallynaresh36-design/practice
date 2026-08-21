<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>ShopEasy - Products</title>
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
        <h2>Our Products</h2>
        <div class="grid">
            <c:forEach var="p" items="${products}">
                <div class="card">
                    <h3><c:out value="${p.name}"/></h3>
                    <p class="category"><c:out value="${p.category}"/></p>
                    <p><c:out value="${p.description}"/></p>
                    <p class="price">Rs. <c:out value="${p.price}"/></p>
                    <form action="cart" method="post">
                        <input type="hidden" name="productId" value="${p.id}"/>
                        <button type="submit" class="btn">Add to Cart</button>
                    </form>
                </div>
            </c:forEach>
        </div>
    </main>
</body>
</html>

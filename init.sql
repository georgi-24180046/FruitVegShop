CREATE DATABASE FruitVegShop;
GO

USE FruitVegShop;
GO

CREATE TABLE products (
    id INT PRIMARY KEY,
    name NVARCHAR(100) NOT NULL,
    category NVARCHAR(50) NOT NULL,
    price FLOAT NOT NULL,
    qty INT NOT NULL,
    origin NVARCHAR(50)
);
GO

INSERT INTO products (id, name, category, price, qty, origin) VALUES
(101, N'Домати розови', N'Зеленчук', 4.80, 50, N'България'),
(102, N'Краставици', N'Зеленчук', 3.60, 40, N'България'),
(103, N'Ябълки Златна превъзходна', N'Плод', 2.90, 80, N'България'),
(104, N'Портокали', N'Плод', 3.20, 60, N'Гърция'),
(105, N'Банани', N'Плод', 3.50, 70, N'Еквадор');
GO
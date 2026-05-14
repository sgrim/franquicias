// MongoDB initialization script
// Creates the franchisedb database with proper user and indexes

db = db.getSiblingDB('franchisedb');

db.createUser({
    user: 'franchiseuser',
    pwd: 'franchisepass',
    roles: [
        { role: 'readWrite', db: 'franchisedb' }
    ]
});

db.createCollection('franchises');

// Create indexes for better query performance
db.franchises.createIndex({ "name": 1 }, { unique: true, name: "idx_franchise_name" });
db.franchises.createIndex({ "branches.name": 1 }, { name: "idx_branch_name" });
db.franchises.createIndex({ "branches.products.name": 1 }, { name: "idx_product_name" });

print('MongoDB franchisedb initialized successfully');

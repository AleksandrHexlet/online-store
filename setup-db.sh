#!/bin/bash

set -e

echo "🗄️  Setting up Database..."

# Check if PostgreSQL is installed
if ! command -v psql &> /dev/null; then
    echo "❌ PostgreSQL is not installed. Please install PostgreSQL first."
    exit 1
fi

# Database connection parameters
DB_USER="store_user"
DB_NAME="online_store"
DB_PASSWORD="store_pass"
DB_HOST="localhost"

echo "📝 Creating database user..."
psql -U postgres -h $DB_HOST -tc "SELECT 1 FROM pg_roles WHERE rolname = '$DB_USER'" | grep -q 1 || \
    psql -U postgres -h $DB_HOST -c "CREATE USER $DB_USER WITH PASSWORD '$DB_PASSWORD';"

echo "📁 Creating database..."
psql -U postgres -h $DB_HOST -tc "SELECT 1 FROM pg_database WHERE datname = '$DB_NAME'" | grep -q 1 || \
    psql -U postgres -h $DB_HOST -c "CREATE DATABASE $DB_NAME OWNER $DB_USER;"

echo "🔐 Granting privileges..."
psql -U postgres -h $DB_HOST -c "GRANT ALL PRIVILEGES ON DATABASE $DB_NAME TO $DB_USER;"
psql -U postgres -h $DB_HOST -d $DB_NAME -c "GRANT ALL ON SCHEMA public TO $DB_USER;"

echo "✅ Database setup complete!"
echo "📊 Connection: postgresql://$DB_USER:$DB_PASSWORD@$DB_HOST:5432/$DB_NAME"

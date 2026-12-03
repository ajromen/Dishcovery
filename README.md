# Dishcovery
Fullstack recipe search app

# Running

```bash
# Backend (API + database), from the project root
docker compose up --build -d
```

> first time before running run: `docker volume create dishcovery-db-data`


# Za pisanje query-ja
> docker exec -it dishcovery-db psql -U postgres -d dishcovery

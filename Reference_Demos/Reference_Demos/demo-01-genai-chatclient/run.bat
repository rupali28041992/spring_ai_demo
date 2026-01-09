docker run -e POSTGRES_USER=root -e POSTGRES_PASSWORD=root -e POSTGRES_DB=mydatabase --name my_postgres -p 5432:5432 -d pgvector/pgvector:pg16
docker run --name pgadmin-container -p 5050:80 -e PGADMIN_DEFAULT_EMAIL=root@root.com -e PGADMIN_DEFAULT_PASSWORD=root -d dpage/pgadmin4

docker stop ollama
docker rm ollama
docker run -d -v ollama:/root/.ollama -p 11434:11434 --name ollama ollama/ollama
docker exec -itd ollama ollama run llama3
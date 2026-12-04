This is a Note backend service. It has endpoints to fetch based on note Id and UserId. There is a POST endpoint
to create a new note, as well as a PUT to update existing and delete to remove.

Each endpoint returns a standardized API response, with metadata about the endpoint and content from the service layer. This allows for front end consistency when querying the backend, and can be expanded to provide additional error content.

I chose to use Spring Data and JPA as it makes the DAO layer of the application lightweight and easy to maintain. No SQL needs to be written and I can continue to use POJOs. Spring data derives the queries as well.

I used in memory H2 DB for simplicity of testing and setup. In a real world scenario I would choose to use MongoDB for flexibility. 

Lombok manages boilerplate code.

With additional time, I would enhance the error handling and HTTP response code to better reflect the reality of the error 
(404 if note not found, 409 for conflict, 400 for bad request, etc)

I would also add concurrency checks for updating notes.

I would expand the Note object to have further granularity for notes. Importance, subject matter, etc. This could then be queried to get notes pertaining to certain projects or importance. I would accomplish this by adding additional fields to the notes POJO, then create a new endpoint or enhance the current get by user to take an optional list of parameters. This could be done using something like an optional map of data points and values. Then a query could be built to return based on that map if present

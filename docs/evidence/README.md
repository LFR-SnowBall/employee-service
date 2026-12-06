# Evidence of operation

Screenshots of the running service, following the same flows as the README examples.

| File | Flow | Expected result |
|---|---|---|
| `00-create-one.png` | `POST /employees` with one employee | `201` and a one-element array |
| `01-create-bulk.png` | `POST /employees` with an array | `201` and the created employees |
| `02-list.png` | `GET /employees` | `200` and the employee list |
| `03-byid.png` | `GET /employees/{id}` | `200` and that employee |
| `04-search.png` | `GET /employees/search?name=luis` | `200` and the matching employees |
| `05-update.png` | `PUT /employees/{id}` with two fields | `200` and the updated fields |
| `06-delete.png` | `DELETE /employees/{id}` | `204` |
| `07-not-found.png` | `GET /employees/1` after deleting it | `404` with the error body |
| `08-validation.png` | `POST /employees` with a missing surname | `400` with the failing index |
| `09-swagger.png` | Swagger UI | The six operations listed |

The same walkthrough is also recorded in `evidence.mov` (540p, compressed for the repository).
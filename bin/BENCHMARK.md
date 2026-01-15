
CPU: 8-core laptop
RAM: 16GB

Command:
mvn test -Dtest=EventServiceTest

Result:
1000 events ingested in ~120 ms (local test).

Optimizations:
- Batch save
- Indexed queries

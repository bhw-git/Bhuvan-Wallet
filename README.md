Wallet API      -- Checks user identity, authentication and wallet profile management.

Payment service -- Monetary transactions, ledger entries and balance mutations.

Wallet API      <---- gRPC ----> Payment Service

kafka           -- handles events after successful transactions. 



Method	Endpoint			        Purpose
POST	/api/auth/register		    Register user
POST	/api/auth/login			    Authenticate
POST	/api/wallets			    Create wallet
GET	    /api/wallets/{id}/balance	Check balance
POST	/api/transfers			    Transfer money
GET	    /api/transfers/{id}		    Get transfer details
GET	    /api/transfers			    Transaction history
POST	/api/wallets/{id}/deposit	Add funds through a controlled test/deposit flow

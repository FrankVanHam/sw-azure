
const { app } = require('@azure/functions');

app.http('Calculate', {
    methods: ['GET'],
    authLevel: 'function',
    handler: async (request, context) => {
        const aText = request.query.get('a');
        const bText = request.query.get('b');
        const operation = request.query.get('operation');

        const a = Number(aText);
        const b = Number(bText);

        if (aText === null || bText === null ||
            aText.trim() === '' || bText.trim() === '' ||
            !Number.isFinite(a) || !Number.isFinite(b)) {
            return {
                status: 400,
                jsonBody: { error: 'Valid parameters a and b are required' }
            };
        }

        let result;

        switch (operation) {
            case 'add':
                result = a + b;
                break;
            case 'subtract':
                result = a - b;
                break;
            case 'multiply':
                result = a * b;
                break;
            case 'divide':
                if (b === 0) {
                    return {
                        status: 400,
                        jsonBody: { error: 'Division by zero' }
                    };
                }
                result = a / b;
                break;
            default:
                return {
                    status: 400,
                    jsonBody: { error: 'Unsupported operation' }
                };
        }

        return {
            status: 200,
            jsonBody: { a, b, operation, result }
        };
    }
});
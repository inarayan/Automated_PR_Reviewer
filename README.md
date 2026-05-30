# Bitbucket PR Reviewer

An automated Spring Boot application that listens to Bitbucket webhook notifications for pull requests and uses Anthropic Claude AI to review code changes and post feedback directly to the PR.

## Features

- 🔔 Receives Bitbucket webhook notifications for PR events
- 📥 Fetches PR diffs from Bitbucket API
- 🤖 Uses Anthropic Claude AI for intelligent code review
- 💬 Posts detailed review comments back to Bitbucket PR
- ⚡ Asynchronous processing to avoid blocking webhooks
- 🔒 Secure authentication with Bitbucket API

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- Bitbucket account with repository access
- Anthropic Claude API key
- Bitbucket App Password or OAuth token

## Configuration

### 1. Update `application.properties`

Edit `src/main/resources/application.properties` with your credentials:

```properties
# Bitbucket Configuration
bitbucket.username=YOUR_BITBUCKET_USERNAME
bitbucket.app-password=YOUR_BITBUCKET_APP_PASSWORD
bitbucket.workspace=YOUR_WORKSPACE_NAME

# Anthropic Claude Configuration
anthropic.api.key=YOUR_ANTHROPIC_API_KEY
```

### 2. Generate Bitbucket App Password

1. Go to Bitbucket Settings → Personal Settings → App passwords
2. Create a new app password with these permissions:
   - **Repositories**: Read, Write
   - **Pull requests**: Read, Write
3. Copy the generated password to `application.properties`

### 3. Get Anthropic API Key

1. Sign up at https://console.anthropic.com/
2. Navigate to API Keys section
3. Create a new API key
4. Copy the key to `application.properties`

## Building the Application

```bash
cd /Users/indrabijaynarayan/Downloads/bitbucket-pr-reviewer
mvn clean package
```

## Running the Application

```bash
mvn spring-boot:run
```

The application will start on port **8081**.

## Setting Up Bitbucket Webhook

### 1. Configure Webhook in Bitbucket

1. Go to your Bitbucket repository
2. Navigate to **Repository Settings** → **Webhooks**
3. Click **Add webhook**
4. Configure:
   - **Title**: PR Reviewer
   - **URL**: `http://your-server:8081/webhook/bitbucket`
   - **Status**: Active
   - **Triggers**: Select:
     - Pull request created
     - Pull request updated

### 2. For Local Development (Using ngrok)

If testing locally, use ngrok to expose your local server:

```bash
ngrok http 8081
```

Use the ngrok URL in your webhook configuration:
```
https://your-ngrok-url.ngrok.io/webhook/bitbucket
```

## API Endpoints

### Webhook Endpoint
- **POST** `/webhook/bitbucket`
  - Receives Bitbucket webhook notifications
  - Processes PR created and updated events

### Health Check
- **GET** `/webhook/health`
  - Returns application health status

## How It Works

1. **Webhook Reception**: Bitbucket sends a webhook notification when a PR is created or updated
2. **Diff Retrieval**: Application fetches the PR diff from Bitbucket API
3. **AI Review**: Sends the diff to Claude AI with a structured review prompt
4. **Comment Posting**: Parses Claude's response and posts formatted review comments to the PR

## Review Output Format

The AI review includes:
- 📝 **Summary**: Brief overview of changes
- 🔍 **Detailed Feedback**: Specific comments with:
  - File name and line number
  - Severity level (INFO, WARNING, ERROR)
  - Issue description
  - Suggested improvements
- ✅ **Overall Assessment**: Final review conclusion

## Example Review Comment

```markdown
## 🤖 AI Code Review

### Summary
Added new authentication service with JWT token generation

### Detailed Feedback

#### ⚠️ src/main/java/AuthService.java (Line 45)
**WARNING**: Hardcoded secret key detected
**Suggestion**: Move secret key to environment variables or secure configuration

#### ℹ️ src/main/java/UserController.java (Line 23)
**INFO**: Consider adding input validation for email format
**Suggestion**: Use @Email annotation or custom validator

### Overall Assessment
Code changes look good overall. Address the security concern with the hardcoded secret key before merging.
```

## Troubleshooting

### Application won't start
- Check Java version: `java -version` (should be 17+)
- Verify port 8081 is available
- Check application.properties for correct configuration

### Webhook not triggering
- Verify webhook URL is accessible from internet
- Check Bitbucket webhook delivery logs
- Ensure webhook is configured for correct events

### API authentication errors
- Verify Bitbucket app password has correct permissions
- Check Anthropic API key is valid
- Review application logs for detailed error messages

### Review not posting to PR
- Verify Bitbucket credentials have write permissions
- Check application logs for API errors
- Ensure workspace and repository names are correct

## Logs

Application logs are output to console. Key log messages:
- `Received Bitbucket webhook event` - Webhook received
- `Processing PR #X` - PR review started
- `Fetching PR diff` - Retrieving diff from Bitbucket
- `Requesting review from Claude` - Sending to AI
- `Posting review comments` - Posting results back

## Security Considerations

- Never commit `application.properties` with real credentials
- Use environment variables for sensitive data in production
- Consider implementing webhook signature verification
- Use HTTPS in production environments
- Rotate API keys regularly

## Production Deployment

For production deployment:

1. Use environment variables instead of application.properties:
```bash
export BITBUCKET_USERNAME=your_username
export BITBUCKET_APP_PASSWORD=your_password
export ANTHROPIC_API_KEY=your_key
```

2. Update application.properties to use environment variables:
```properties
bitbucket.username=${BITBUCKET_USERNAME}
bitbucket.app-password=${BITBUCKET_APP_PASSWORD}
anthropic.api.key=${ANTHROPIC_API_KEY}
```

3. Deploy to cloud platform (AWS, Azure, GCP, Heroku, etc.)

4. Configure webhook URL to point to production server

## License

This project is provided as-is for educational and commercial use.

## Support

For issues or questions, check application logs and verify configuration settings.
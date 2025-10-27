package com.cs309.websocket3.chat;

import java.io.IOException;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.Random;

import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import static java.lang.Integer.parseInt;

@Controller      // this is needed for this to be an endpoint to springboot
@ServerEndpoint(value = "/chat/{username}")  // this is Websocket url
public class ChatSocket {

  // cannot autowire static directly (instead we do it by the below
  // method
	private static MessageRepository msgRepo; 

	/*
   * Grabs the MessageRepository singleton from the Spring Application
   * Context.  This works because of the @Controller annotation on this
   * class and because the variable is declared as static.
   * There are other ways to set this. However, this approach is
   * easiest.
	 */
	@Autowired
	public void setMessageRepository(MessageRepository repo) {
		msgRepo = repo;  // we are setting the static variable
	}

	// Store all socket session and their corresponding username.
	private static Map<Session, String> sessionUsernameMap = new Hashtable<>();
	private static Map<String, Session> usernameSessionMap = new Hashtable<>();

	private final Logger logger = LoggerFactory.getLogger(ChatSocket.class);

	@OnOpen
	public void onOpen(Session session, @PathParam("username") String username) 
      throws IOException {
        logger.info("[onOpen] " + username);

        if (usernameSessionMap.containsKey(username)) {
            System.out.println(session);
            session.getBasicRemote().sendText("Username already exists");
            session.close();
        }

    // store connecting user information
		sessionUsernameMap.put(session, username);
		usernameSessionMap.put(username, session);

		//Send chat history to the newly connected user
		sendMessageToPArticularUser(username, getChatHistory());
		
    // broadcast that new user joined
		String message = "User:" + username + " has Joined the Chat";
		broadcast(message);
	}


	@OnMessage
	public void onMessage(Session session, String message) throws IOException {

		// Handle new messages
		logger.info("Entered into Message: Got Message:" + message);
		String username = sessionUsernameMap.get(session);
        if (message.equals(".History")) {
            postChatHistory();
        }

        if (message.equals(".ClearHistory")) {
            msgRepo.deleteAll();
        }

        if (message.startsWith(".Roulette")) {
            // strip command
            String betRaw = message.substring(".Roulette".length()).trim().toLowerCase();

            // validate bet
            boolean isColorBet = betRaw.equals("red") || betRaw.equals("black") || betRaw.equals("green");
            boolean isZeroZero = betRaw.equals("00");
            boolean isNumberBet = false;
            int betNum = -1;

            if (!isColorBet && !isZeroZero) {
                try {
                    betNum = Integer.parseInt(betRaw);
                    isNumberBet = (betNum >= 0 && betNum <= 36);
                } catch (NumberFormatException ignore) {
                    // not a number; leave isNumberBet=false
                }
            }

            if (!(isColorBet || isZeroZero || isNumberBet)) {
                broadcast(username + ": [roulette] Invalid bet. Usage: .Roulette {red|black|green|0|00|1..36}");
                return;
            }

            // spin wheel: 0..37 where 37 == "00"
            Random rand = new Random();
            int spin = rand.nextInt(38);

            String landedNumber = (spin == 0) ? "0" : (spin == 37) ? "00" : String.valueOf(spin);
            String landedColor  = (spin == 0 || spin == 37) ? "green"
                    : isRed(spin) ? "red" : "black";

            broadcast("[roulette] Spinning... landed on " + landedNumber + " (" + landedColor + ")");

            boolean win = false;
            if (isColorBet) {
                win = betRaw.equals(landedColor);
            } else if (isZeroZero) {
                win = (spin == 37);
            } else { // numeric bet 0..36
                win = (spin != 37 && betNum == spin); // spin==37 means "00", not a number
            }

            if (win) {
                broadcast("[roulette] " + username + " WON! 🎉");
            } else {
                broadcast("[roulette] " + username + " lost. Try again!");
            }
        }


        // Direct message to a user using the format "@username <message>"
		if (message.startsWith("@")) {
			String destUsername = message.split(" ")[0].substring(1); 

      // send the message to the sender and receiver
			sendMessageToPArticularUser(destUsername, "[DM] " + username + ": " + message);
			sendMessageToPArticularUser(username, "[DM] " + username + ": " + message);

		} 
    else { // broadcast
			broadcast(username + ": " + message);
		}

		// Saving chat history to repository
		msgRepo.save(new Message(username, message));
	}


	@OnClose
	public void onClose(Session session) throws IOException {
		logger.info("Entered into Close");

    // remove the user connection information
		String username = sessionUsernameMap.get(session);
		sessionUsernameMap.remove(session);
		usernameSessionMap.remove(username);

    // broadcase that the user disconnected
		String message = username + " disconnected";
		broadcast(message);
	}


	@OnError
	public void onError(Session session, Throwable throwable) {
		// Do error handling here
		logger.info("Entered into Error");
		throwable.printStackTrace();
	}


	private void sendMessageToPArticularUser(String username, String message) {
		try {
			usernameSessionMap.get(username).getBasicRemote().sendText(message);
		} 
    catch (IOException e) {
			logger.info("Exception: " + e.getMessage().toString());
			e.printStackTrace();
		}
	}


	private void broadcast(String message) {
		sessionUsernameMap.forEach((session, username) -> {
			try {
				session.getBasicRemote().sendText(message);
			} 
      catch (IOException e) {
				logger.info("Exception: " + e.getMessage().toString());
				e.printStackTrace();
			}

		});

	}
	

  // Gets the Chat history from the repository
	private String getChatHistory() {
		List<Message> messages = msgRepo.findAll();
    
    // convert the list to a string
		StringBuilder sb = new StringBuilder();
		if(messages != null && messages.size() != 0) {
			for (Message message : messages) {
				sb.append(message.getUserName() + ": " + message.getContent() + " \t " +message.getSent() + "\n");
			}
		}
		return sb.toString();
	}

    private void postChatHistory() {
        List<Message> messages = msgRepo.findAll();

        // convert the list to a string
        StringBuilder sb = new StringBuilder();
        if(messages != null && messages.size() != 0) {
            for (Message message : messages) {
                broadcast(message.getUserName() + ": " + message.getContent() + " \t " +message.getSent() + "\n");
            }
        }
    }

    // American roulette RED numbers
    private static final java.util.Set<Integer> REDS = java.util.Set.of(
            1,3,5,7,9,12,14,16,18,19,21,23,25,27,30,32,34,36
    );

    private static boolean isRed(int n) {
        return REDS.contains(n); // valid only for 1..36; caller handles 0/00
    }

} // end of Class

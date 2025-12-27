package MyPackage;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Date;
import java.util.Scanner;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

@WebServlet("/MyServlet")
public class MyServlet extends HttpServlet {
	
	private static final long serialVersionUID = 1L;
     
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		response.getWriter().append("Served at: ").append(request.getContextPath());
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		//input from index.html
		String city = request.getParameter("city");
		//API setup
		String apiKey = "37f852b29e2bfe93f68aa0313a33d13c";
		//creating the URL for the OpenWeatherMap API request
		String apiUrl = "https://api.openweathermap.org/data/2.5/weather?q="+city+"&appid="+apiKey;
		
		URL url = new URL(apiUrl.trim());
		
		HttpURLConnection connection = (HttpURLConnection)url.openConnection();
		connection.setRequestMethod("GET");
		
		InputStream stream = connection.getInputStream();
		InputStreamReader streamReader = new InputStreamReader(stream);
		
		StringBuilder requestContant = new StringBuilder();
		
		Scanner scanner = new Scanner(streamReader);
		
		while (scanner.hasNext()) {
			requestContant.append(scanner.nextLine());
		}
		scanner.close();
		
		//TypeCansting  parsing the data into JSON;
		Gson gson = new Gson();
		JsonObject JsonObject = gson.fromJson(requestContant.toString(),JsonObject.class);
		
		//date & time
		long dateTimestamp = JsonObject.get("dt").getAsLong()*1000;
		String Date = new Date(dateTimestamp).toString();
		
		//Temperature
		double temperaturekelvin = JsonObject.getAsJsonObject("main").get("temp").getAsDouble();
		int temperatureCelsius = (int) (temperaturekelvin - 273.15);
		
		//humidity
		int humidity = JsonObject.getAsJsonObject("main").get("humidity").getAsInt();
		
		//windSpeed
		double windSpeed = JsonObject.getAsJsonObject("wind").get("speed").getAsDouble();
		
		//weather
		String weather = JsonObject.getAsJsonArray("weather").get(0).getAsJsonObject().get("main").getAsString();
		
		request.setAttribute("date", Date);
		request.setAttribute("city", city);
		request.setAttribute("teamperature", temperatureCelsius);
		request.setAttribute("weathercondition", weather);
		request.setAttribute("humidity", humidity);
		request.setAttribute("windSpeed", windSpeed);
		request.setAttribute("weatherData", requestContant.toString());
		
		connection.disconnect();
		
		request.getRequestDispatcher("index.jsp").forward(request, response);
	}

}

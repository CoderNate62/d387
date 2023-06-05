Advanced Java
D387
Student: Nathaniel Allen

Section A:
Initially, in GitLab, a pipeline was run for D387 Advanced Java. The initial files were synced to the local machine and then a new repository initially named “D387” and then renamed to “_D387” was created. (Note: The initial name was not allowed to be “_D387” as outlined in the instructions, so the repository was renamed after initial creation.) The initial files that had been given were uploaded to this repository. “WGU-Evaluation” was invited/added as a member with reporter access to the newly created repository.

Section B:
README file will be created utilizing the text from this document.
URL for GitLab repository: https://gitlab.com/nall171/d387.git

Between Section B and C:
A test run of the Angular front end application was conducted by navigating to the \src\main\UI\ folder (with the package.json file) in Powershell and running the command “npm install” and then “ng serve”. While running, navigation to http://localhost:4200/ in the local browser was tested and confirmed to be working properly.
A test run of the Spring back end application was conducted by navigating to the root directory (with the pom.xml file) and using Maven to compile and run the Spring Boot application by using the command “mvn spring-boot:run”. While running, linkage to http://localhost:8080/ was confirmed.

Section C:
Section C, Part 1:
Two properties files were created in the resources directory (located at src/main/resources) with the file names messages_en.properties (for English) and messages_fr.properties (for French). Additionally, a messages.properties file was added because Spring Boot seemed to require it as a default to be present even if not used.
	messages.properties file contents: welcome.message=Welcome to Landon Hotel!
	messages_en.properties file contents: welcome.message=Welcome to Landon Hotel!
	messages_fr.properties file contents: welcome.message=Bienvenue à l'Hôtel Landon!
Next, a service was created to fetch the messages. This file was contained in a newly created service directory and given the package name of LocalizationService.java. 
src/main/java/edu/wgu/d387_sample_code/service/LocalizationService.java contents:
package edu.wgu.d387_sample_code.service;

import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Locale;

@Service
public class LocalizationService {

    private final MessageSource messageSource;

    @Autowired
    public LocalizationService(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    public String getWelcomeMessage(Locale locale) {
        return messageSource.getMessage("welcome.message", null, locale);
    }
}

Next, a controller was created for handling the request to display the messages in both languages. It will also display the messaging on the command line of the back end while running.
src/main/java/edu/wgu/d387_sample_code/controller/HomeController.java contents: 
package edu.wgu.d387_sample_code.controller;

import edu.wgu.d387_sample_code.service.LocalizationService;
import org.hibernate.mapping.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@RestController
public class HomeController {

    private final LocalizationService localizationService;

    public HomeController(LocalizationService localizationService) {
        this.localizationService = localizationService;
    }

    @GetMapping("/")
    public ConcurrentMap<String, String> displayWelcomeMessage() throws InterruptedException {
        // Create a map to store the messages
        ConcurrentMap<String, String> messages = new ConcurrentHashMap<>();

        // Create threads for English and French
        Thread thread1 = new Thread(() -> {
            String message = localizationService.getWelcomeMessage(Locale.ENGLISH);
            System.out.println("English Message: " + message);
            messages.put("English", message);
        });

        Thread thread2 = new Thread(() -> {
            String message = localizationService.getWelcomeMessage(Locale.FRENCH);
            System.out.println("French Message: " + message);
            messages.put("French", message);
        });

        // Start the threads
        thread1.start();
        thread2.start();

        // Wait for both threads to finish
        thread1.join();
        thread2.join();

        // Return the messages
        return messages;
    }
}

Next, in the front end files, a welcome.service.ts file was created to make the HTTP GET request to the endpoint that was previously exposed by the HomeController.java file.
src/main/UI/src/app/welcome.service.ts contents:
// welcome.service.ts

import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class WelcomeService {
  constructor(private http: HttpClient) {}

  getWelcomeMessage(): Observable<any> {
    return this.http.get<any>('http://localhost:8080/');
  }
}

The next step was to modify the app.component.ts file to inject the WelcomeService and call getWelcomeMessage() when the component was initialized.

src/main/UI/src/app/app.component.ts as modified:
import { Component, OnInit } from '@angular/core';
import {FormControl, FormGroup} from '@angular/forms';
import {HttpClient, HttpResponse,HttpHeaders} from "@angular/common/http";
import { Observable } from 'rxjs';
import {map} from "rxjs/operators";
import { WelcomeService } from './welcome.service';


@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent implements OnInit{

  // Adding a new field for the welcome message
  welcomeMessage: any;

  constructor(
    private httpClient: HttpClient,
    private welcomeService: WelcomeService
  ) {
    this.welcomeMessage = '';
  }

  private baseURL:string='http://localhost:8080';

  private getUrl:string = this.baseURL + '/room/reservation/v1/';
  private postUrl:string = this.baseURL + '/room/reservation/v1';
  public submitted!:boolean;
  roomsearch! : FormGroup;
  rooms! : Room[];
  request!:ReserveRoomRequest;
  currentCheckInVal!:string;
  currentCheckOutVal!:string;

  ngOnInit(){
    this.roomsearch= new FormGroup({
      checkin: new FormControl(' '),
      checkout: new FormControl(' ')
    });

    this.welcomeService.getWelcomeMessage().subscribe(
      (message) => {
        this.welcomeMessage = message;
      },
      (error) => {
        console.error('Error retrieving welcome message', error);
      }
    );

    const roomsearchValueChanges$ = this.roomsearch.valueChanges;

    roomsearchValueChanges$.subscribe(x => {
      this.currentCheckInVal = x.checkin;
      this.currentCheckOutVal = x.checkout;
    });
  }

    onSubmit({value,valid}:{value:Roomsearch,valid:boolean}){
      this.getAll().subscribe(

        rooms => {console.log(Object.values(rooms)[0]);this.rooms=<Room[]>Object.values(rooms)[0]; }


      );
    }
    reserveRoom(value:string){
      this.request = new ReserveRoomRequest(value, this.currentCheckInVal, this.currentCheckOutVal);

      this.createReservation(this.request);
    }
    createReservation(body:ReserveRoomRequest) {
      let bodyString = JSON.stringify(body); // Stringify payload
      let headers = new Headers({'Content-Type': 'application/json'}); // ... Set content type to JSON
     // let options = new RequestOptions({headers: headers}); // Create a request option

     const options = {
      headers: new HttpHeaders().append('key', 'value'),

    }

      this.httpClient.post(this.postUrl, body, options)
        .subscribe(res => console.log(res));
    }

  /*mapRoom(response:HttpResponse<any>): Room[]{
    return response.body;
  }*/

    getAll(): Observable<any> {


       return this.httpClient.get(this.baseURL + '/room/reservation/v1?checkin='+ this.currentCheckInVal + '&checkout='+this.currentCheckOutVal, {responseType: 'json'});
    }

  }



export interface Roomsearch{
    checkin:string;
    checkout:string;
  }




export interface Room{
  id:string;
  roomNumber:string;
  price:string;
  links:string;

}
export class ReserveRoomRequest {
  roomId:string;
  checkin:string;
  checkout:string;

  constructor(roomId:string,
              checkin:string,
              checkout:string) {

    this.roomId = roomId;
    this.checkin = checkin;
    this.checkout = checkout;
  }
}

/*
var ROOMS: Room[]=[
  {
  "id": "13932123",
  "roomNumber" : "409",
  "price" :"20",
  "links" : ""
},
{
  "id": "139324444",
  "roomNumber" : "509",
  "price" :"30",
  "links" : ""
},
{
  "id": "139324888",
  "roomNumber" : "609",
  "price" :"40",
  "links" : ""
}
] */

Finally, the welcome message was placed into the app.component.html file to display at the top of the page in both English and French.
src/main/UI/src/app/app.component.html from lines 5 to 11, with the addition of the English and French messages:
<div class="hgroup">
  <h1>Landon Hotel</h1>
  <h2>London, Ontario</h2>
      <h2>{{ welcomeMessage?.English }}</h2>
      <h2>{{ welcomeMessage?.French }}</h2>
  <p><a href="/#welcome"><img src="assets/images/arrow.png" alt="down arrow"></a></p>
</div>

After these changes, it was discovered that there was an issue with the CORS policy that governs the incoming allowed connections to the back end, so a configuration file named CORSConfig.java was added to properly allow incoming connections.
src/main/java/edu/wgu/d387_sample_code/config/CORSConfig.java contents:
package edu.wgu.d387_sample_code.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CORSConfig {

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")
                        .allowedOrigins("*")
                        .allowedMethods("*");
            }
        };
    }
}

After these modifications, the back end and front end were initialized and the user interface was tested. Both the English and French greetings were displayed at the top of the page, as required.
Add/commit/push changes to main via git.
 

Section C, Part 2:
The price for rooms was initially displayed in USD ($) only. To convert to the other requested currencies, a rate of 1 USD ($) = 1.34 CAD ($) and 1 USD ($) = 0.93 euros (€) was used.
src/main/UI/src/app/app.component.html lines 78-83 after modification:
<td>
  <strong>Room #: {{room.roomNumber}}</strong><br/>
  <strong>Price in USD: ${{+room.price | number:'1.2-2'}}</strong><br/>
  <strong>Price in CAD: C${{(+room.price * 1.34) | number:'1.2-2'}}</strong><br/>
  <strong>Price in EUR: €{{(+room.price * 0.93) | number:'1.2-2'}}</strong>
</td>

The ”+” operator was used in front of room.price to convert the value into a number for display and the mathematical operation. (Note: The method used is static for the price conversions and to get live rates would require fetching from a continually updated data source.)
Add/commit/push changes to main via git.

Section C, Part 3:
(Note: The instructions did not specify where to display the information for the live presentation, so it is displayed directly above the example images above the “Book a Room” section on the home page.)
A Java method (TimeConverter.java) was created to convert times between Eastern Time (ET), Mountain Time (MT), and Coordinated Universal Time (UTC). This method will take three parameters: the original time, the original time zone, and the target time zone.
src/main/java/edu/wgu/d387_sample_code/util/TimeConverter.java contents:
package edu.wgu.d387_sample_code.util;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public class TimeConverter {

    private static DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

    public static String convertTimeZone(LocalDateTime time, ZoneId originalZoneId, ZoneId targetZoneId) {
        ZonedDateTime originalDateTime = time.atZone(originalZoneId);
        ZonedDateTime targetDateTime = originalDateTime.withZoneSameInstant(targetZoneId);
        return targetDateTime.format(formatter);
    }
}

Next, to display the time for different time zones, another method was created.
src/main/java/edu/wgu/d387_sample_code/convertor/PresentationTime.java contents:
package edu.wgu.d387_sample_code.convertor;

import edu.wgu.d387_sample_code.util.TimeConverter;

import java.time.LocalDateTime;
import java.time.ZoneId;

public class PresentationTime {

        public static String displayPresentationTime(LocalDateTime presentationTime, ZoneId originalTimeZone) {
            String etTime = TimeConverter.convertTimeZone(presentationTime, originalTimeZone, ZoneId.of("America/New_York"));
            String mtTime = TimeConverter.convertTimeZone(presentationTime, originalTimeZone, ZoneId.of("America/Denver"));
            String utcTime = TimeConverter.convertTimeZone(presentationTime, originalTimeZone, ZoneId.of("UTC"));

            return "Online live presentation at Landon Hotel will be held at:\n" +
                    "Eastern Time (ET): " + etTime + "\n" +
                    "Mountain Time (MT): " + mtTime + "\n" +
                    "Coordinated Universal Time (UTC): " + utcTime;
        }
    }

Then, modifications were made to the controller HomeController.java to allow for an API call.
src/main/java/edu/wgu/d387_sample_code/controller/HomeController.java lines 15 to 20:
import edu.wgu.d387_sample_code.convertor.PresentationTime;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.time.ZoneId;

src/main/java/edu/wgu/d387_sample_code/controller/HomeController.java lines 62 to 77:
@GetMapping("/presentation-time")
public ResponseEntity<String> getPresentationTime(
        @RequestParam int year,
        @RequestParam int month,
        @RequestParam int day,
        @RequestParam int hour,
        @RequestParam int minute,
        @RequestParam String originalTimeZone) {

    LocalDateTime presentationTime = LocalDateTime.of(year, month, day, hour, minute);
    ZoneId originalZoneId = ZoneId.of(originalTimeZone);

    String etTime = PresentationTime.displayPresentationTime(presentationTime, originalZoneId);

    return ResponseEntity.ok(etTime);
}

This allowed for GET requests to localhost:8080 in the form of http://localhost:8080/presentation-time?year=2023&month=6&day=4&hour=15&minute=0&originalTimeZone=America/New_York
Which would return a response in the form of:
Online live presentation at Landon Hotel will be held at:
Eastern Time (ET): 15:00
Mountain Time (MT): 13:00
Coordinated Universal Time (UTC): 19:00

Following these backend modifications, modifications were made to two frontend files. The first, app.component.ts, allowed for API calls to the backend to retrieve the relevant times:
src/main/UI/src/app/app.component.ts line 18:
public presentationTime: any; // Adding this field for the presentation time

src/main/UI/src/app/app.component.ts line 60 to 75:
  this.getPresentationTime();
}

getPresentationTime() {
  const year = 2023;
  const month = 6;
  const day = 4;
  const hour = 15;
  const minute = 0;
  const originalTimeZone = 'America/New_York';
  const url = `http://localhost:8080/presentation-time?year=${year}&month=${month}&day=${day}&hour=${hour}&minute=${minute}&originalTimeZone=${originalTimeZone}`;

  this.httpClient.get(url, {responseType: 'text'}).subscribe((data) => {
    this.presentationTime = data;
  });
}

The final code modification was to the app.component.html file to display the relevant text, located above the example images above the “Book a Room” section on the home page.
src/main/UI/src/app/app.component.html lines 28 to 30:
<div *ngIf="presentationTime" style="white-space: pre-line;">
  {{presentationTime}}<br><br>
</div>

Add/commit/push changes to main via git.

Section D:
Section D, Part 1 & 2:
First, a Maven package was created using the command “mvn clean package” from the command prompt in the correct file location for the project. This resulted in a .jar file being created

Next, a Dockerfile was created that: 
1) started with a base image using Java 17, 
2) set the working directory in the container to /app,
3) copied the .jar file created previously from the target folder to the working directory
4) exposed port 8080 for the host machine, and
5) ran the app when the container launched.

Syntax of the Dockerfile:



Next, the command “docker build -t my-app .” was used in the command line:

Next, the command “docker run -p 8080:8080 --name D387_010139087 my-app” was used, per the instructions given to include D387_[student ID]. 


In another window, it was confirmed that the application was running in the container using the “docker ps” command to see all currently running docker processes.



Add/commit/push changes to main via git.

Section D, Part 3:
Describe how you would deploy the current multithreaded Spring application to the cloud. Include the name of the cloud service provider you would use.
To deploy the multithreaded Spring application for a hotel like Landon Hotel in this project, I would likely use Microsoft Azure as the cloud service provider, primarily due to its robust support for Java and the seamless integration it provides with Spring Boot.
Here are the steps I would follow to implement this deployment:
1. Prepare the Application: This involves ensuring the Spring application is correctly configured and ready for deployment. The application should be successfully packaged into a JAR file using Maven (with mvn package command) as was accomplished in this exercise.
2. Dockerize the Application: Containerization is key for cloud deployments, so this Dockerization that was accomplished in this exercise was key.
3. Push the Docker Image to Azure Container Registry (ACR): Create a container registry in Azure to store the Docker images. Then, push the Docker image of the application to ACR. This allows Azure to pull the image when deploying the application.
4. Create an Azure Kubernetes Service (AKS) Cluster: AKS is a managed container orchestration service provided by Azure. It is responsible for running, scaling, and managing Docker containers. A cluster consists of a group of nodes (VMs) that can run the containers.
5. Deploy the Application to AKS: Create a deployment configuration file that describes how the application should be deployed. This includes the Docker image to use (from ACR), the number of replicas (to handle multithreading/multiple requests), and other configuration details. Apply this configuration to the AKS cluster to start the deployment.
6. Expose Your Application: Expose your application to the internet using a Kubernetes service of type LoadBalancer. This will automatically create an Azure Load Balancer that routes traffic to the application.
7. Configure Auto-Scaling (Optional): If the demand for your application is expected to have peaks and valleys, I could optionally configure Kubernetes auto-scaling rules based on CPU utilization or other custom metrics.
8. Monitor the Application: Use Azure Monitor and Azure Log Analytics to monitor the performance of the application and the underlying infrastructure. These tools provide valuable insights into how the application is performing and can help identify areas for improvement.
9. Set Up Continuous Deployment (Optional): Optionally, I could set up a continuous deployment pipeline using Azure DevOps or GitHub Actions. This will automatically build, test, and deploy the application whenever changes are pushed to the Git repository.
10. Secure The Application: Use Azure Active Directory (AAD) and Role-Based Access Control (RBAC) for authenticating users and authorizing access to the application.
It is important to remember to test the application thoroughly at every stage to ensure that it behaves as expected. The exact details and complexity of these steps can vary depending on the specific requirements of the application.

Section E:
Project was exported from the IDE as a compressed file and submitted. This file was converted into both a README and pdf for submission as well.

Repository Branch History
As requested in part A, here is a repository branch history:


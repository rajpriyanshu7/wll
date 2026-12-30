package com.ash.assistant;
public class PlannerTest {
 static int passed=0;
 static void check(String input,String... expected){
  var steps=Planner.parse(input);if(steps.size()!=expected.length)throw new AssertionError(input);
  for(int i=0;i<expected.length;i++)if(!steps.get(i).toString().equals(expected[i]))throw new AssertionError(input+" => "+steps);
  passed++;
 }
 static void reject(String s){try{Planner.parse(s);throw new AssertionError("Accepted "+s);}catch(IllegalArgumentException ok){passed++;}}
 public static void main(String[] args){
  check("Hey Ash, open Instagram","OPEN  Instagram");check("Instagram kholo","OPEN  Instagram");
  check("Open Chrome then scroll down","OPEN  Chrome","SCROLL  down");
  check("search youtube for JEE physics","YOUTUBE  JEE physics");check("read screen","READ");
  check("type Hello there","TYPE  Hello there");check("go home","HOME");check("likho Namaste","TYPE  Namaste");
  check("open bluetooth settings","SETTINGS  bluetooth");check("open Chrome aur phir tap Search","OPEN  Chrome","TAP  Search");
  check("fill Name with Priyanshu","FILL  Name ← Priyanshu");reject("");reject("make a payment");reject("delete all messages");reject("open Chrome then buy a phone");reject("open A then open B then open C then open D then open E then open F then open G");
  System.out.println("PASS "+passed+" planner checks");
 }
}

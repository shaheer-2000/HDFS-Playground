# Hadoop-Playground

## 1. Basic HDFS + MapReduce Lab
This is a basic introductory lab for HDFS and the MapReduce framework.

### Problem
You are provided with a `temperature.csv`, containing temperature readings from different stations. You need to find the max temperature for each station.

### Steps
#### Running the HDFS Cluster
- Run `docker compose build` to build the custom `Dockerfile` for the `namenode` service
- Run `export HADOOP_HOME=/opt/hadoop` to set the `HADOOP_HOME` environment variable required by the `namenode` container
- Run `docker compose up -d` to get the HDFS "cluster" up
- Run `docker exec -it hadoop-playground-namenode-1 /bin/sh` to `exec` into the `namenode` container

#### Running the MapReduce Job
Now that you are inside the `namenode` container:
- Run `export HADOOP_HOME=/opt/hadoop` to set the `HADOOP_HOME` environment variable inside the container
- Run `export HADOOP_CLASSPATH=$(hadoop classpath):/usr/lib/jvm/java-1.8.0-openjdk/lib/tools.jar` to add `hadoop classpath` and `tools.jar` to the `HADOOP_CLASSPATH` (we'll need `tools.jar` to run `javac` to compile our `java` code)
- Run `cd /dfs` to change over to the `/dfs` directory, which is a binded volume
- Run `hadoop com.sun.tools.javac.Main MaxTemperature.java` to compile the code, it'll create `MaxTemperature.class`, `MaxTemperature#TempMapper.class` & `MaxTemperature$TempReducer.class` in the same directory
- Run `jar cf maxtemp.jar MaxTemperature*.class` to package all `.class` files prefixed with `MaxTemperature*` into `maxtemp.jar`
- Run `hdfs dfs -mkdir -p /user/student/input` to create the `/user/student/input` directories in HDFS
- Run `hdfs dfs -put /dfs/temperature.csv /user/student/input/` to copy the `temperature.csv` to `/user/student/input` directory
- Run `hadoop jar maxtemp.jar MaxTemperature /user/student/input /user/student/output` to run the MapReduce job
- After successful completion of the job, run `hdfs dfs -ls /user/student/output` to verify the `output` directory contains files
- Run `hdfs dfs -cat /user/student/output/part-r-00000`, and you should see:
```
ISB     26
KHI     29
LHR     31
```
- Run `hdfs dfs -get /user/student/output ./hdfs_output` to copy the files in the `output` directory to a new directory, `hdfs_output` in your current directory
- Run `cat hdfs_output/part-r-00000` to verify the file was copied correctly
- Run `hdfs dfs -rm -r /user/student/output` so that the output directory is freshly recreated on each run of the job


import java.io.IOException;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.mapreduce.Reducer;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;

public class MaxTemperature {
	public static class TempMapper extends Mapper<Object, Text, Text, IntWritable> {
		private Text station = new Text();
		private IntWritable temp = new IntWritable();

		public void map(Object key, Text value, Context context) throws IOException, InterruptedException {
			String[] fields = value.toString().split(",");
			if (fields.length == 5 && !fields[0].equals("Station")) {
				station.set(fields[0]);
				temp.set(Integer.parseInt(fields[4]));

				context.write(station, temp);
			}
		}
	}

	public static class TempReducer extends Reducer<Text, IntWritable, Text, IntWritable> {
		public void reduce(Text key, Iterable<IntWritable> values, Context context) throws IOException, InterruptedException {
			int maxTemp = Integer.MIN_VALUE;
			
			for (IntWritable val : values) {
				maxTemp = Math.max(maxTemp, val.get());
			}

			context.write(key, new IntWritable(maxTemp));
		}
	}

	public static void main(String[] args) throws Exception {
		Configuration conf = new Configuration();
		Job job = Job.getInstance(conf, "max temperature");
		
		job.setJarByClass(MaxTemperature.class);
		job.setMapperClass(TempMapper.class);

		job.setReducerClass(TempReducer.class);
		job.setOutputKeyClass(Text.class);
		job.setOutputValueClass(IntWritable.class);
		
		FileInputFormat.addInputPath(job, new Path(args[0]));
		FileOutputFormat.setOutputPath(job, new Path(args[1]));

		System.exit(job.waitForCompletion(true) ? 0 : 1);
	}
}

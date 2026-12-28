/*
* Copyright (c) Joan-Manuel Marques 2013. All rights reserved.
* DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
*
* This file is part of the practical assignment of Distributed Systems course.
*
* This code is free software: you can redistribute it and/or modify
* it under the terms of the GNU General Public License as published by
* the Free Software Foundation, either version 3 of the License, or
* (at your option) any later version.
*
* This code is distributed in the hope that it will be useful,
* but WITHOUT ANY WARRANTY; without even the implied warranty of
* MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
* GNU General Public License for more details.
*
* You should have received a copy of the GNU General Public License
* along with this code.  If not, see <http://www.gnu.org/licenses/>.
*/

package recipes_service.tsae.data_structures;



import java.io.Serializable;
import java.util.Arrays;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import edu.uoc.dpcs.lsim.logger.LoggerManager.Level;
import lsim.library.api.LSimLogger;

/**
 * @author Joan-Manuel Marques
 * December 2012
 *
 */
public class TimestampVector implements Serializable{
	// Only for the zip file with the correct solution of phase1.Needed for the logging system for the phase1. sgeag_2018p 
//	private transient LSimCoordinator lsim = LSimFactory.getCoordinatorInstance();
	// Needed for the logging system sgeag@2017
//	private transient LSimWorker lsim = LSimFactory.getWorkerInstance();
	
	private static final long serialVersionUID = -765026247959198886L;
	/**
	 * This class stores a summary of the timestamps seen by a node.
	 * For each node, stores the timestamp of the last received operation.
	 */
	
	private ConcurrentHashMap<String, Timestamp> timestampVector= new ConcurrentHashMap<String, Timestamp>();
	
	public TimestampVector (List<String> participants){
		// create and empty TimestampVector
		for (Iterator<String> it = participants.iterator(); it.hasNext(); ){
			String id = it.next();
			// when sequence number of timestamp < 0 it means that the timestamp is the null timestamp
			timestampVector.put(id, new Timestamp(id, Timestamp.NULL_TIMESTAMP_SEQ_NUMBER));
		}
	}

	/**
	 * Updates the timestamp vector with a new timestamp. 
	 * @param timestamp
	 */
	public synchronized void updateTimestamp(Timestamp timestamp){
		LSimLogger.log(Level.TRACE, "Updating the TimestampVectorInserting with the timestamp: "+timestamp);

		if (timestamp == null)
			return;
		String node = timestamp.getHostid();
		Timestamp lastReceived = timestampVector.get(node);
		// nodes not belonging to the group are not part of the summary
		if (lastReceived == null)
			return;
		// the summary only moves forward: keep the greatest timestamp per node
		if (lastReceived.compare(timestamp) < 0)
			timestampVector.put(node, timestamp);
	}
	
	/**
	 * merge in another vector, taking the elementwise maximum
	 * @param tsVector (a timestamp vector)
	 */
	public synchronized void updateMax(TimestampVector tsVector){
		if (tsVector == null)
			return;

		for (Map.Entry<String, Timestamp> entry : tsVector.timestampVector.entrySet()){
			String node = entry.getKey();
			Timestamp other = entry.getValue();
			if (other == null)
				continue;
			Timestamp lastReceived = timestampVector.get(node);
			// nodes not belonging to the group are not part of the summary
			if (lastReceived == null)
				continue;
			// keep the greatest timestamp per node
			if (lastReceived.compare(other) < 0)
				timestampVector.put(node, other);
		}
	}
	
	/**
	 * 
	 * @param node
	 * @return the last timestamp issued by node that has been
	 * received.
	 */
	public synchronized Timestamp getLast(String node){
		if (node == null)
			return null;
		return timestampVector.get(node);
	}
	
	/**
	 * merges local timestamp vector with tsVector timestamp vector taking
	 * the smallest timestamp for each node.
	 * After merging, local node will have the smallest timestamp for each node.
	 *  @param tsVector (timestamp vector)
	 */
	public synchronized void mergeMin(TimestampVector tsVector){
		if (tsVector == null)
			return;
		for (Map.Entry<String, Timestamp> entry : timestampVector.entrySet()){
			String node = entry.getKey();
			Timestamp lastReceived = entry.getValue();
			Timestamp other = tsVector.timestampVector.get(node);
			if (lastReceived == null || other == null)
				continue;
			if (lastReceived.compare(other) > 0)
				timestampVector.put(node, other);
		}
	}
	
	/**
	 * clone
	 */
	public synchronized TimestampVector clone(){
		TimestampVector copy = new TimestampVector(Collections.<String>emptyList());
		copy.timestampVector.putAll(this.timestampVector);
		return copy;
	}
	
	/**
	 * equals
	 */
	@Override
	public synchronized boolean equals(Object obj){
		if (obj == null || getClass() != obj.getClass())
			return false;
		TimestampVector otherVector = (TimestampVector) obj;
		if (timestampVector == null) {
			return otherVector.timestampVector == null;
		}
		return timestampVector.equals(otherVector.timestampVector);
	}

	/**
	 * toString
	 */
	@Override
	public synchronized String toString() {
		String all="";
		if(timestampVector==null){
			return all;
		}
		for(Enumeration<String> en=timestampVector.keys(); en.hasMoreElements();){
			String name=en.nextElement();
			if(timestampVector.get(name)!=null)
				all+=timestampVector.get(name)+"\n";
		}
		return all;
	}
}
